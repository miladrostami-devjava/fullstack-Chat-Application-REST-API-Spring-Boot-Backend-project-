package com.onlinechat.domain.model;


import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attachments")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Attachment {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileType; // image, video, document, etc.

    @Column(nullable = false)
    private String fileUrl; // لینک ذخیره‌سازی

    @Column(nullable = false)
    private Long fileSize; // به بایت

    @Column(nullable = false)
    private Instant uploadedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id")
    private ChatMessage chatMessage;

    private String mimeType; // مثال: image/png, video/mp4, application/pdf

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private ChatRoom room;


    @Column(name = "storage_path", nullable = false)
    private String storagePath;             // physical path relative to storage root

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private ChatUser uploadedBy;

}
