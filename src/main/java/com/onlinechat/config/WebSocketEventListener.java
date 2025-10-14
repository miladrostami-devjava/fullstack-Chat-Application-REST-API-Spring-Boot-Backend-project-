package com.onlinechat.config;

import com.onlinechat.domain.dto.ChatRoomDTO;
import com.onlinechat.domain.dto.websoket.PresenceDTO;
import com.onlinechat.service.ChatRoomService;
import com.onlinechat.service.UserService;
import com.onlinechat.service.UserSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final UserSessionService userSessionService;
    private final ChatRoomService chatRoomService;
    private final UserService userService;
/*    @Autowired
    public WebSocketEventListener(SimpMessagingTemplate messagingTemplate, UserSessionService userSessionService, ChatRoomService chatRoomService) {
        this.messagingTemplate = messagingTemplate;
        this.userSessionService = userSessionService;
        this.chatRoomService = chatRoomService;
    }*/

  /*  @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = sha.getUser();
        String sessionId = sha.getSessionId();
        if (principal != null) {
            String username = principal.getName();
            // create or update session (without room for now)
            userSessionService.createOrUpdateSession(sessionId, getUserIdByUsername(username), null);
            // optionally broadcast global presence
            messagingTemplate.convertAndSend("/topic/online", username + " connected");
        }
    }
*/

    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = sha.getUser();
        String sessionId = sha.getSessionId();
        if (principal != null) {
            String username = principal.getName();
            UUID userId = getUserIdByUsername(username);
            // create or update session (no room associated yet)
            userSessionService.createOrUpdateSession(sessionId, userId, null);
            messagingTemplate.convertAndSend("/topic/online", username + " connected");
        }
    }


    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = sha.getUser();
        String sessionId = sha.getSessionId();
        if (principal != null) {
            String username = principal.getName();
            // delete session
            userSessionService.deleteSession(sessionId);
            // get userId then rooms
            UUID userId = getUserIdByUsername(username);
            List<ChatRoomDTO> rooms = chatRoomService.getRoomsForUser(userId);
            for (ChatRoomDTO roomDto : rooms) {
                UUID roomId = roomDto.getId();
                PresenceDTO presence = new PresenceDTO();
                presence.setRoomId(roomId);
                presence.setUsername(username);
                // get online usernames for room (from userSessionService)
                presence.setOnlineUsernames(userSessionService.getOnlineUsernamesByRoom(roomId));
                messagingTemplate.convertAndSend("/topic/rooms/" + roomId + "/presence", presence);
            }
        }
    }



/*    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = sha.getUser();
        String sessionId = sha.getSessionId();
        if (principal != null) {
            String username = principal.getName();
            // delete session
            userSessionService.deleteSession(sessionId);
            // broadcast leave to rooms user was in
            List<UUID> rooms = chatRoomService.findRoomsForUsername(username)
                    .stream().map(ChatRoomDTO::getId).collect(Collectors.toList());
            for (UUID roomId : rooms) {
                PresenceDTO presence = new PresenceDTO();
                presence.setRoomId(roomId);
                presence.setUsername(username);
                presence.setOnlineUsernames(chatRoomService.getOnlineUsernames(roomId));
                messagingTemplate.convertAndSend("/topic/rooms/" + roomId + "/presence", presence);
            }
        }
    }*/

    private UUID getUserIdByUsername(String username) {
        return userService.getByUsername(username).getId();
    }
}
