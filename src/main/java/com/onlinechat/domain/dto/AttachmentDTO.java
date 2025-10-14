package com.onlinechat.domain.dto;


import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AttachmentDTO {
    private UUID id;
    private String fileName;
    private String fileType;
    private String fileUrl;
    private Long fileSize;
    private Instant uploadedAt;
    private UUID chatMessageId; // برای ارجاع به پیام
    private String mimeType;
    private UUID uploadedById;
    private String uploadedByUsername;
}
