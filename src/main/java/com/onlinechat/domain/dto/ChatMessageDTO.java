package com.onlinechat.domain.dto;

import com.onlinechat.domain.model.enums.MessageType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDTO {

    private UUID id;
    private UUID roomId;
    private UUID senderId;
    private String senderUsername;
    private String content;

    private MessageType type;
    private Instant timestamp;
    private Instant editedAt; // ویرایش
    private UUID parentMessageId; // ریپلای / Thread
    private String roomName;


}
