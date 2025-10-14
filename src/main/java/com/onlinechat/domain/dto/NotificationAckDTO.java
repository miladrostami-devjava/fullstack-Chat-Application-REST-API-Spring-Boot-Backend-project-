package com.onlinechat.domain.dto;

import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationAckDTO {
    private UUID notificationId;
    private UUID userId; // optional - معمولاً principal هم کافی است
}
