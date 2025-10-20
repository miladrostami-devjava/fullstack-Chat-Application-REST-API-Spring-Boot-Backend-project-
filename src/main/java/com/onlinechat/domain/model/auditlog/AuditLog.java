package com.onlinechat.domain.model.auditlog;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue
    private UUID id;

    private String entityType; // ChatUser / Role / Permission
    private UUID entityId;

    private String action; // CREATE, UPDATE, DELETE, ASSIGN_ROLE, UNASSIGN_ROLE
    private String performedBy; // username یا userId که تغییر را انجام داده

    @Lob
    private String oldValue; // JSON قدیم (اختیاری)

    @Lob
    private String newValue; // JSON جدید (اختیاری)

    private LocalDateTime timestamp;


}
