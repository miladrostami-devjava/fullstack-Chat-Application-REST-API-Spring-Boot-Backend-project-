package com.onlinechat.config;


import com.onlinechat.security.jwt.JwtTokenProvider;
import com.onlinechat.service.ChatRoomService;
import com.onlinechat.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.security.access.AccessDeniedException;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Component
//@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {


    private final   JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService ;

   // private final @Lazy ChatRoomService chatRoomService= context.getBean(ChatRoomService.class);

   // private final ChatRoomService chatRoomService;
   private final ApplicationContext applicationContext; // inject context


    public JwtChannelInterceptor(@Lazy JwtTokenProvider jwtTokenProvider,
                                 CustomUserDetailsService userDetailsService,
                                   ApplicationContext applicationContext) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    //   this.chatRoomService =  chatRoomService;
        this.applicationContext = applicationContext;
    }

/*

    public JwtChannelInterceptor(JwtTokenProvider jwtTokenProvider,
                                 CustomUserDetailsService userDetailsService,
                                 @Lazy ChatRoomService chatRoomService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
        //  this.chatRoomService =  chatRoomService;
    }
*/



    private final Logger log = LoggerFactory.getLogger(JwtChannelInterceptor.class);



/*    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        // 1) HANDLE CONNECT: extract token from native headers and set Principal (Authentication)
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            List<String> auth = accessor.getNativeHeader("Authorization");
            String token = null;

            if (auth != null && !auth.isEmpty()) {
                String header = auth.get(0);
                if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
                    token = header.substring(7);
                }
            } else {
                // also allow "token" header or query param if client sends it
                List<String> tokenHeader = accessor.getNativeHeader("token");
                if (tokenHeader != null && !tokenHeader.isEmpty()) {
                    token = tokenHeader.get(0);
                }
            }

            if (token != null && jwtTokenProvider.validateToken(token)) {
                String username = jwtTokenProvider.getUsernameFromToken(token);
                try {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    accessor.setUser(authenticationToken); // this is crucial so controllers get principal
                    // Note: do not set SecurityContextHolder here for each message (optional)
                    log.debug("STOMP CONNECT authenticated: {}", username);
                } catch (Exception ex) {
                    log.warn("Failed to load user details for username from token: {}", username, ex);
                }
            } else {
                log.debug("No valid token found on STOMP CONNECT");
            }
        }

        // 2) HANDLE SUBSCRIBE: check permissions to subscribe to protected destinations
        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            Principal principal = accessor.getUser();
            String dest = accessor.getDestination();

            // If not authenticated, deny subscribe for protected destinations
            if (dest != null && dest.startsWith("/topic/rooms/")) {
                if (principal == null) {
                    throw new AccessDeniedException("Not authenticated for subscribing to: " + dest);
                }
                String username = principal.getName();
                try {
                    String roomIdStr = dest.substring("/topic/rooms/".length()).split("/")[0];
                    UUID roomId = UUID.fromString(roomIdStr);

                    // chatRoomService.isParticipant should check membership and room visibility
                    boolean allowed = chatRoomService.isParticipant(roomId, username) || hasRoleAdmin(principal);
                    if (!allowed) {
                        throw new AccessDeniedException("Not allowed to subscribe to room " + roomId);
                    }
                } catch (IllegalArgumentException iae) {
                    // invalid UUID, deny subscribe
                    throw new AccessDeniedException("Invalid room id in subscribe destination: " + dest);
                }
            }
        }

        return message;
    }


    */






    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            List<String> auth = accessor.getNativeHeader("Authorization");
            String token = null;
            if (auth != null && !auth.isEmpty()) {
                String header = auth.get(0);
                if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
                    token = header.substring(7);
                }
            } else {
                List<String> tokenHeader = accessor.getNativeHeader("token");
                if (tokenHeader != null && !tokenHeader.isEmpty()) token = tokenHeader.get(0);
            }

            if (token != null && jwtTokenProvider.validateToken(token)) {
                String username = jwtTokenProvider.getUsernameFromToken(token);
                try {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    accessor.setUser(authenticationToken);
                    log.debug("STOMP CONNECT authenticated: {}", username);
                } catch (Exception ex) {
                    log.warn("Failed to load user details for username from token: {}", username, ex);
                }
            }
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            Principal principal = accessor.getUser();
            String dest = accessor.getDestination();

            if (dest != null && dest.startsWith("/topic/rooms/")) {
                if (principal == null) {
                    throw new AccessDeniedException("Not authenticated for subscribing to: " + dest);
                }
                String roomIdStr = dest.substring("/topic/rooms/".length()).split("/")[0];
                UUID roomId = UUID.fromString(roomIdStr);
                String username = principal.getName();

                // **runtime lookup** برای جلوگیری از dependency cycle
                ChatRoomService chatRoomService = applicationContext.getBean(ChatRoomService.class);

                boolean allowed = chatRoomService.isParticipant(roomId, username) || hasRoleAdmin(principal);
                if (!allowed) {
                    throw new AccessDeniedException("Not allowed to subscribe to room " + roomId);
                }
            }
        }

        return message;
    }







    private boolean hasRoleAdmin(Principal p) {
        if (p instanceof Authentication a) {
            return a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));
        }
        return false;
    }
}
