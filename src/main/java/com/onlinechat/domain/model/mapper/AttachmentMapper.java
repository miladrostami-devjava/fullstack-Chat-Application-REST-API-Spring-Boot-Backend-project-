package com.onlinechat.domain.model.mapper;


import com.onlinechat.domain.dto.AttachmentDTO;
import com.onlinechat.domain.model.Attachment;
import org.springframework.stereotype.Component;

@Component
public class AttachmentMapper {

    public static AttachmentDTO toDTO(Attachment attachment) {
        if (attachment == null) return null;
        return AttachmentDTO.builder()
                .id(attachment.getId())
                .fileName(attachment.getFileName())
                .fileType(attachment.getFileType())
                .fileUrl(attachment.getFileUrl())
                .fileSize(attachment.getFileSize())
                .uploadedAt(attachment.getUploadedAt())
                .chatMessageId(attachment.getChatMessage() != null ? attachment.getChatMessage().getId() : null)
                .mimeType(attachment.getMimeType())
                .uploadedById(attachment.getUploadedBy() != null ? attachment.getUploadedBy().getId() : null)
                .uploadedByUsername(attachment.getUploadedBy() != null ? attachment.getUploadedBy().getUsername() : null)
                .build();
    }

    public static Attachment toEntity(AttachmentDTO dto) {
        if (dto == null) return null;
        return Attachment.builder()
                .id(dto.getId())
                .fileName(dto.getFileName())
                .fileType(dto.getFileType())
                .fileUrl(dto.getFileUrl())
                .fileSize(dto.getFileSize())
                .uploadedAt(dto.getUploadedAt())
                .uploadedAt(dto.getUploadedAt())
                .mimeType(dto.getMimeType())
                // chatMessage باید توسط Service ست شود
                .build();
    }
}
