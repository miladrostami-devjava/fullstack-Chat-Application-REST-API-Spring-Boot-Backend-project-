package com.onlinechat.domain.dto.auditlog;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditLogResponse {
    private UUID id;
    private String entityName;
    private UUID entityId;
    private String actionType;
    private String changedBy;
    private LocalDateTime changedAt;
    private Object oldValue;
    private Object newValue;
}
