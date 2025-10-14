package com.onlinechat.domain.dto;


import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserSessionDTO {
    private UUID id;
    private String sessionId;
    private UUID userId;
    private UUID roomId;
    private Instant lastActiveAt;
}

