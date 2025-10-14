package com.onlinechat.domain.dto;

import com.onlinechat.domain.model.MessageReaction;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MessageReactionDTO {
    private UUID id;
    private UUID messageId;
    private UUID userId;
    private String username;
    private String emoji;
    private Instant timestamp;

    public static MessageReactionDTO fromEntity(MessageReaction r) {
        return MessageReactionDTO.builder()
                .id(r.getId())
                .messageId(r.getMessage().getId())
                .userId(r.getUser().getId())
                .username(r.getUser().getUsername())
                .emoji(r.getEmoji())
                .timestamp(r.getTimestamp())
                .build();
    }
}
