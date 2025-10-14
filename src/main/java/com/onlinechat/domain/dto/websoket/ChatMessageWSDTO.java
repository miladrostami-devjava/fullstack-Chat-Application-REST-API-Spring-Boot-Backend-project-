package com.onlinechat.domain.dto.websoket;

import com.onlinechat.domain.model.enums.MessageType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ChatMessageWSDTO {
    private UUID id;
    private UUID roomId;
    private String senderUsername;
    private UUID senderId;
    private MessageType messageType;
    private String content;
    private MessageType type; // JOIN, LEAVE, MESSAGE, TYPING, READ
    private Instant timestamp;
    private String sender;
}
