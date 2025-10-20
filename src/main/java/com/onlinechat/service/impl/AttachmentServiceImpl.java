package com.onlinechat.service.impl;

import com.onlinechat.domain.dto.AttachmentDTO;
import com.onlinechat.domain.model.Attachment;
import com.onlinechat.domain.model.ChatMessage;
import com.onlinechat.domain.model.ChatRoom;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.enums.Role;
import com.onlinechat.domain.model.mapper.AttachmentMapper;
import com.onlinechat.exception.BadRequestException;
import com.onlinechat.exception.ResourceNotFoundException;
import com.onlinechat.repository.AttachmentRepository;
import com.onlinechat.repository.ChatMessageRepository;
import com.onlinechat.repository.ChatRoomRepository;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.service.AttachmentService;
import com.onlinechat.service.ChatRoomService;
import com.onlinechat.storage.FileStorageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@org.springframework.transaction.annotation.Transactional(readOnly = true)
public class AttachmentServiceImpl implements AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final ChatMessageRepository messageRepository;
    private final ChatRoomRepository roomRepository;
    private final ChatUserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ChatRoomService chatRoomService;


    @Value("${attachment.max-size:10485760}") // default 10MB
    private long maxSize;
    @Value("${attachment.allowed-types:image/png,image/jpeg,image/gif,application/pdf,video/mp4}")
    private String allowedTypesCsv;


    private Set<String> allowedTypesSet() {
        return Arrays.stream(allowedTypesCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }


    @Override
    @Transactional
    @PreAuthorize("@chatRoomService.isParticipant(#roomId, principal.username) or hasRole('ADMIN')")

    public AttachmentDTO uploadAttachment(AttachmentDTO dto, UUID messageId, UUID roomId) {
        Attachment attachment = AttachmentMapper.toEntity(dto);

        if (messageId != null) {
            ChatMessage message = messageRepository.findById(messageId)
                    .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));
            attachment.setChatMessage(message);
        }

        if (roomId != null) {
            ChatRoom room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + roomId));
            attachment.setRoom(room);
        }

        attachment.setUploadedAt(Instant.now());
        Attachment saved = attachmentRepository.save(attachment);
        return AttachmentMapper.toDTO(saved);
    }


    @Override
    @Transactional
    @PreAuthorize("@chatRoomService.isParticipant(#roomId, principal?.username) or hasRole('ADMIN')")
    public AttachmentDTO uploadAttachment(MultipartFile file, UUID messageId, UUID roomId, String uploaderUsername) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        // size check
        if (file.getSize() > maxSize) {
            throw new BadRequestException("File size exceeds allowed limit (" + maxSize + " bytes)");
        }

        // mime/type check
        String mime = file.getContentType();
        Set<String> allowed = allowedTypesSet();
        if (mime == null || !allowed.stream().anyMatch(m -> mime.equalsIgnoreCase(m) || mime.startsWith(m.split("/")[0] + "/"))) {
            throw new BadRequestException("File type is not allowed: " + mime);
        }

        // determine subfolder e.g. chat/{roomId} or general
        String subFolder = (roomId != null) ? ("chat/" + roomId.toString()) : "general";

        // store file physically
        String storagePath = fileStorageService.saveFile(file, subFolder);

        // build attachment entity
        Attachment attachment = Attachment.builder()
                .fileName(file.getOriginalFilename())
                .fileType(determineFileTypeFromMime(mime))
                .mimeType(mime)
                .fileSize(file.getSize())
                .storagePath(storagePath)
                .uploadedAt(Instant.now())
                .build();

        if (messageId != null) {
            ChatMessage message = messageRepository.findById(messageId)
                    .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));
            attachment.setChatMessage(message);
            if (attachment.getRoom() == null && message.getRoom() != null) {
                attachment.setRoom(message.getRoom());
            }
        }

        if (roomId != null) {
            ChatRoom room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + roomId));
            attachment.setRoom(room);
        }

        // set uploader
        ChatUser uploader = userRepository.findByUsername(uploaderUsername)
                .orElse(null);
        if (uploader != null) attachment.setUploadedBy(uploader);

        // persist (first save to get id)
        Attachment saved = attachmentRepository.save(attachment);

        // set fileUrl -> endpoint to download by id
        String fileUrl = "/api/attachments/download/" + saved.getId();
        saved.setFileUrl(fileUrl);
        Attachment updated = attachmentRepository.save(saved);

        return AttachmentMapper.toDTO(updated);
    }

    private String determineFileTypeFromMime(String mime) {
        if (mime == null) return "file";
        if (mime.startsWith("image/")) return "image";
        if (mime.startsWith("video/")) return "video";
        if (mime.startsWith("audio/")) return "audio";
        if (mime.contains("pdf") || mime.contains("msword") || mime.contains("officedocument")) return "document";
        return "file";
    }



/*
    @Override
    public AttachmentDTO getById(UUID id) {
        Attachment a = attachmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found: " + id));
        return AttachmentMapper.toDTO(a);
    }

    @Override
    public List<AttachmentDTO> getAttachmentsByMessage(UUID messageId) {
        return attachmentRepository.findByChatMessage_Id(messageId)
                .stream()
                .map(AttachmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttachmentDTO> getImagesByRoom(UUID roomId) {
        return attachmentRepository.findImagesByRoom(roomId)
                .stream()
                .map(AttachmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttachmentDTO> getAttachmentsByType(String mimeType) {
        return attachmentRepository.findByType(mimeType)
                .stream()
                .map(AttachmentMapper::toDTO)
                .collect(Collectors.toList());
    }

*/


    @Override
    @Transactional
    @PreAuthorize("@attachmentService.isOwnerOrAdmin(#id, principal.username)")
    public void deleteById(UUID id) {
        Attachment a = attachmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found: " + id));
        // delete physical file first
        if (a.getStoragePath() != null) {
            fileStorageService.deleteFile(a.getStoragePath());
        }
        attachmentRepository.delete(a);
    }


    @Override
    public List<AttachmentDTO> getAttachmentsByMessage(UUID messageId) {
        return attachmentRepository.findByChatMessage_Id(messageId)
                .stream()
                .map(AttachmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttachmentDTO> getImagesByRoom(UUID roomId) {
        return attachmentRepository.findImagesByRoom(roomId)
                .stream()
                .map(AttachmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttachmentDTO> getAttachmentsByType(String mimeType) {
        return attachmentRepository.findByType(mimeType)
                .stream()
                .map(AttachmentMapper::toDTO)
                .collect(Collectors.toList());
    }

/*
    @Override
    @Transactional
    @PreAuthorize("@attachmentService.isOwnerOrAdmin(#id, principal.username)")
    public void deleteById(UUID id) {
        if (!attachmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Attachment not found: " + id);
        }
        attachmentRepository.deleteById(id);
    }
*/

  /*  @Override
    @Transactional
    @PreAuthorize("@attachmentService.isOwnerOrAdminByMessage(#messageId, principal.username)")
    public void deleteByMessageId(UUID messageId) {
        attachmentRepository.deleteByChatMessageId(messageId);
    }
*/


    @Override
    @Transactional
    @PreAuthorize("@attachmentService.isOwnerOrAdminByMessage(#messageId, principal.username)")
    public void deleteByMessageId(UUID messageId) {
        // fetch attachments, delete files and DB entries
        List<Attachment> list = attachmentRepository.findByChatMessage_Id(messageId);
        for (Attachment a : list) {
            if (a.getStoragePath() != null) {
                fileStorageService.deleteFile(a.getStoragePath());
            }
        }
        attachmentRepository.deleteByChatMessageId(messageId);
    }



  /*  @Override
    public boolean isOwnerOrAdmin(UUID attachmentId, String username) {
        Optional<Attachment> opt = attachmentRepository.findById(attachmentId);
        if (opt.isEmpty()) return false;
        Attachment a = opt.get();
        if (a.getUploadedBy() != null && a.getUploadedBy().getUsername().equals(username)) return true;

        // check role
        Optional<ChatUser> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            Set<com.onlinechat.domain.model.Role> r = userOpt.get().getRoles();
            if (r == Role.ADMIN) return true;
        }
        return false;
    }*/

    @Override
    public boolean isOwnerOrAdmin(UUID attachmentId, String username) {
        Optional<Attachment> opt = attachmentRepository.findById(attachmentId);
        if (opt.isEmpty()) return false;

        Attachment attachment = opt.get();

        // بررسی صاحب فایل
        if (attachment.getUploadedBy() != null && attachment.getUploadedBy().getUsername().equals(username)) {
            return true;
        }

        // بررسی نقش ADMIN از دیتابیس
        Optional<ChatUser> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            Set<com.onlinechat.domain.model.Role> roles = userOpt.get().getRoles();
            boolean isAdmin = roles.stream()
                    .anyMatch(role -> role.getName().equalsIgnoreCase("ADMIN"));
            return isAdmin;
        }

        return false;
    }


/*

    @Override
    public boolean isOwnerOrAdminByMessage(UUID messageId, String username) {
        Optional<ChatMessage> mOpt = messageRepository.findById(messageId);
        if (mOpt.isEmpty()) return false;
        ChatMessage m = mOpt.get();
        if (m.getSender() != null && m.getSender().getUsername().equals(username)) return true;
        Optional<ChatUser> userOpt = userRepository.findByUsername(username);
        return userOpt.map(chatUser -> chatUser.getRoles() == Role.ADMIN).orElse(false);
    }
*/


    @Override
    public boolean isOwnerOrAdminByMessage(UUID messageId, String username) {
        Optional<ChatMessage> mOpt = messageRepository.findById(messageId);
        if (mOpt.isEmpty()) return false;

        ChatMessage message = mOpt.get();

        // بررسی صاحب پیام
        if (message.getSender() != null && message.getSender().getUsername().equals(username)) {
            return true;
        }

        // بررسی نقش ADMIN
        Optional<ChatUser> userOpt = userRepository.findByUsername(username);
        return userOpt.map(user ->
                user.getRoles().stream()
                        .anyMatch(role -> role.getName().equalsIgnoreCase("ADMIN"))
        ).orElse(false);
    }



 /*   @Override
    public boolean canAccess(UUID attachmentId, String username) {
        Optional<Attachment> opt = attachmentRepository.findById(attachmentId);
        if (opt.isEmpty()) return false;
        Attachment a = opt.get();

        // owner or admin
        if (a.getUploadedBy() != null && a.getUploadedBy().getUsername().equals(username)) return true;
        Optional<ChatUser> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getRole() == Role.ADMIN) return true;

        // if attachment belongs to room -> check participant
        if (a.getRoom() != null) {
            return chatRoomService.isParticipant(a.getRoom().getId(), username);
        }

        // if attached to message -> check participant of that message's room
        if (a.getChatMessage() != null && a.getChatMessage().getRoom() != null) {
            return chatRoomService.isParticipant(a.getChatMessage().getRoom().getId(), username);
        }

        // otherwise deny
        return false;
    }
*/


    @Override
    public boolean canAccess(UUID attachmentId, String username) {
        Optional<Attachment> opt = attachmentRepository.findById(attachmentId);
        if (opt.isEmpty()) return false;

        Attachment attachment = opt.get();

        // بررسی مالک فایل یا ADMIN
        if (attachment.getUploadedBy() != null && attachment.getUploadedBy().getUsername().equals(username)) {
            return true;
        }
        Optional<ChatUser> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getRoles().stream()
                .anyMatch(role -> role.getName().equalsIgnoreCase("ADMIN"))) {
            return true;
        }

        // اگر فایل به یک اتاق مرتبط است -> بررسی شرکت‌کننده
        if (attachment.getRoom() != null) {
            return chatRoomService.isParticipant(attachment.getRoom().getId(), username);
        }

        // اگر فایل به پیام مرتبط است -> بررسی شرکت‌کننده پیام
        if (attachment.getChatMessage() != null && attachment.getChatMessage().getRoom() != null) {
            return chatRoomService.isParticipant(attachment.getChatMessage().getRoom().getId(), username);
        }

        // دسترسی دیگر داده نمی‌شود
        return false;
    }



    @Override
    public AttachmentDTO getById(UUID id) {
        Attachment attachment = attachmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found: " + id));
        return AttachmentMapper.toDTO(attachment);
    }

    @Override
    public org.springframework.core.io.Resource loadAsResource(UUID id) {
        Attachment attachment = attachmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found: " + id));
        return fileStorageService.loadAsResource(attachment.getFileUrl());
    }

}
