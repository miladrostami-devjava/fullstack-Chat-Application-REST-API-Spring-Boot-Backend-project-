package com.onlinechat.service.publish;


import com.onlinechat.domain.dto.ChatMessageDTO;
import com.onlinechat.domain.model.enums.MessageType;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RoomEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Publish a system join message to room topic and (optionally) push other side effects.
     */
    public void publishJoin(UUID roomId, String username) {
        ChatMessageDTO dto = ChatMessageDTO.builder()
                .roomId(roomId)
                .senderUsername("SYSTEM")
                .content(username + " joined the room")
                .type(MessageType.JOIN)
                .timestamp(Instant.now())
                .build();

        messagingTemplate.convertAndSend("/topic/rooms/" + roomId, dto);
    }

    public void publishLeave(UUID roomId, String username) {
        ChatMessageDTO dto = ChatMessageDTO.builder()
                .roomId(roomId)
                .senderUsername("SYSTEM")
                .content(username + " left the room")
                .type(MessageType.LEAVE)
                .timestamp(Instant.now())
                .build();

        messagingTemplate.convertAndSend("/topic/rooms/" + roomId, dto);
    }

    /**
     * Generic publish for other system messages if needed.
     */
    public void publishSystemMessage(UUID roomId, String content, MessageType type) {
        ChatMessageDTO dto = ChatMessageDTO.builder()
                .roomId(roomId)
                .senderUsername("SYSTEM")
                .content(content)
                .type(type)
                .timestamp(Instant.now())
                .build();
        messagingTemplate.convertAndSend("/topic/rooms/" + roomId, dto);
    }
}
