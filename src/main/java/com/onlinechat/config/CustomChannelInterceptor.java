package com.onlinechat.config;

import com.onlinechat.security.CustomUserDetailsService;
import com.onlinechat.security.jwt.JwtTokenProvider;
import com.onlinechat.service.ChatRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class CustomChannelInterceptor implements ChannelInterceptor {

    private final ChatRoomService chatRoomService;
    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    public CustomChannelInterceptor(ChatRoomService chatRoomService, JwtTokenProvider jwtTokenProvider, CustomUserDetailsService customUserDetailsService, ChatRoomService chatRoomService1, JwtTokenProvider jwtTokenProvider1, CustomUserDetailsService customUserDetailsService1) {

        this.chatRoomService = chatRoomService1;
        this.jwtTokenProvider = jwtTokenProvider1;
        this.customUserDetailsService = customUserDetailsService1;
    }

 /*   @Override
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
            }

            if (token != null && jwtTokenProvider.validateToken(token)) {
                String username = jwtTokenProvider.getUsernameFromToken(token);
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                accessor.setUser(authToken);
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String dest = accessor.getDestination();
            Principal principal = accessor.getUser();

            if (dest != null && dest.startsWith("/topic/rooms/")) {
                String roomIdStr = dest.substring("/topic/rooms/".length()).split("/")[0];
                UUID roomId = UUID.fromString(roomIdStr);
                String username = principal.getName();

                if (!chatRoomService.isParticipant(roomId, username) && !hasRoleAdmin(principal)) {
                    throw new AccessDeniedException("Not allowed to subscribe to room " + roomId);
                }
            }
        }
        return message;
    }
*/
    private boolean hasRoleAdmin(Principal p) {
        if (p instanceof Authentication a) {
            return a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));
        }
        return false;
    }
}
