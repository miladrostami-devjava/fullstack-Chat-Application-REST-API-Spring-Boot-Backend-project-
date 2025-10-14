package com.onlinechat.domain.dto.websoket;

import com.onlinechat.domain.model.enums.NotificationType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class NotificationWSDTO {
    private UUID id;
    private NotificationType type;
    private String content;
    private UUID roomId;
    private UUID messageId;
    private Instant createdAt;
}
