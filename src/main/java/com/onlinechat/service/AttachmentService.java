package com.onlinechat.service;

import com.onlinechat.domain.dto.AttachmentDTO;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface AttachmentService {
    AttachmentDTO uploadAttachment(AttachmentDTO dto, UUID messageId, UUID roomId);

    @Transactional
    @PreAuthorize("@chatRoomService.isParticipant(#roomId, principal?.username) or hasRole('ADMIN')")
    AttachmentDTO uploadAttachment(MultipartFile file, UUID messageId, UUID roomId, String uploaderUsername);

    List<AttachmentDTO> getAttachmentsByMessage(UUID messageId);

    List<AttachmentDTO> getImagesByRoom(UUID roomId);

    List<AttachmentDTO> getAttachmentsByType(String mimeType);

    void deleteById(UUID id);

    void deleteByMessageId(UUID messageId);

    // used by @PreAuthorize expressions
    boolean isOwnerOrAdmin(UUID attachmentId, String username);

    boolean isOwnerOrAdminByMessage(UUID messageId, String username);

    boolean canAccess(UUID attachmentId, String username);



    AttachmentDTO getById(UUID id);

    org.springframework.core.io.Resource loadAsResource(UUID id);

}
