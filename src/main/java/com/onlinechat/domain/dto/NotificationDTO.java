package com.onlinechat.domain.dto;


import com.onlinechat.domain.model.enums.NotificationType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDTO {
    private UUID id;
    private NotificationType type;
    private String content;
    private UUID senderId;   // null برای سیستم
    private UUID receiverId; // null برای notification عمومی یا room
    private UUID roomId;     // null برای notification عمومی
    private Instant createdAt;
    private UUID messageId;
    private String title;
    private boolean read;
}

