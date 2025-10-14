package com.onlinechat.controller;

import com.onlinechat.domain.dto.ChatMessageDTO;
import com.onlinechat.domain.dto.NotificationDTO;
import com.onlinechat.domain.dto.websoket.ChatMessageWSDTO;
import com.onlinechat.domain.dto.websoket.PresenceDTO;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.enums.MessageType;
import com.onlinechat.service.ChatMessageService;
import com.onlinechat.service.ChatRoomService;
import com.onlinechat.service.NotificationService;
import com.onlinechat.service.UserSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.web.exchanges.HttpExchange;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ChatControllerSocket {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageService chatMessageService;
    private final ChatRoomService chatRoomService;
    private final NotificationService notificationService;
    private final UserSessionService userSessionService;

    @MessageMapping("/chat.register/{roomId}")
    public <StompChatMessage> void register(@DestinationVariable String roomId, StompChatMessage message, HttpExchange.Principal principal, SimpMessageHeaderAccessor headerAccessor) {
        String username = principal.getName();
        headerAccessor.getSessionAttributes().put("username", username);
        // add user to room if not already
        chatRoomService.joinRoom(UUID.fromString(roomId), username);
        // broadcast join event
        ChatMessageWSDTO joinMsg = buildSystemMessage(UUID.fromString(roomId), username, MessageType.JOIN);
        messagingTemplate.convertAndSend("/topic/rooms/" + roomId, joinMsg);
        // update presence
        PresenceDTO presence = new PresenceDTO();
        presence.setRoomId(UUID.fromString(roomId));
        presence.setUsername(username);
        presence.setOnlineUsernames(chatRoomService.getOnlineUsernames(UUID.fromString(roomId)));
        messagingTemplate.convertAndSend("/topic/rooms/" + roomId + "/presence", presence);
    }

    @MessageMapping("/chat.send/{roomId}")
    public void sendMessage(@DestinationVariable String roomId, ChatMessageWSDTO msg, Principal principal) {
        String username = principal.getName();
        UUID roomUuid = UUID.fromString(roomId);
        if (!chatRoomService.isParticipant(roomUuid, username) && !isAdmin(principal)) {
            throw new AccessDeniedException("Not a participant");
        }
        // persist message

        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setRoomId(UUID.fromString(roomId));
        dto.setContent(msg.getContent());
        dto.setSenderUsername(username);

        ChatMessageDTO saved = chatMessageService.sendMessage(dto, username);
        // broadcast
        // پخش در Topic اتاق
        messagingTemplate.convertAndSend("/topic/rooms/" + roomId, saved);
        // create notifications for offline participants
        List<ChatUser> offlineUsers = userSessionService.findOfflineParticipants(roomUuid);
        for (ChatUser u : offlineUsers) {
            NotificationDTO n = buildNotificationForMessage(saved, u);
            notificationService.sendNotification(n);
            // optionally push real-time if online (convertToUser)
            messagingTemplate.convertAndSendToUser(u.getUsername(), "/queue/notifications", n);
        }
    }



    private ChatMessageWSDTO buildSystemMessage(UUID roomId, String username, MessageType type) {
        ChatMessageWSDTO msg = new ChatMessageWSDTO();
        msg.setRoomId(roomId);
        msg.setSender("SYSTEM");
        msg.setType(type);
        if (type == MessageType.JOIN) {
            msg.setContent(username + " joined the room");
        } else if (type == MessageType.LEAVE) {
            msg.setContent(username + " left the room");
        }
        msg.setTimestamp(Instant.now());
        return msg;
    }



    private NotificationDTO buildNotificationForMessage(ChatMessageDTO msg, ChatUser receiver) {
        NotificationDTO dto = new NotificationDTO();
        dto.setReceiverId(receiver.getId());
        dto.setTitle("New message in " + msg.getRoomName());
        dto.setContent(msg.getSenderUsername() + ": " + msg.getContent());
        dto.setCreatedAt(Instant.now());
        dto.setRead(false);
        return dto;
    }







    private boolean isAdmin(Principal p) { /* similar to earlier */
        return false;
    }
}
