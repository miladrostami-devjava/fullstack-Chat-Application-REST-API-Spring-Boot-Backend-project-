package com.onlinechat.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "message_reports")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MessageReport {
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id", nullable = false)
    private ChatMessage message;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id", nullable = false)
    private ChatUser reporter;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private Instant reportedAt;
}
