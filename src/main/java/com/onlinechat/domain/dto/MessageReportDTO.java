package com.onlinechat.domain.dto;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MessageReportDTO {
    private UUID id;
    private UUID messageId;
    private UUID reporterId;
    private String reporterUsername;
    private String reason;
    private Instant reportedAt;
}
