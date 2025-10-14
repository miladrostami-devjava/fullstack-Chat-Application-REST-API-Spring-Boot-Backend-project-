package com.onlinechat.controller;

import com.onlinechat.domain.dto.AttachmentDTO;
import com.onlinechat.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.web.exchanges.HttpExchange;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping
    public ResponseEntity<AttachmentDTO> upload(@RequestBody AttachmentDTO dto,
                                                @RequestParam(required = false) UUID messageId,
                                                @RequestParam(required = false) UUID roomId) {
        AttachmentDTO saved = attachmentService.uploadAttachment(dto, messageId, roomId);
        return ResponseEntity.ok(saved);
    }


    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AttachmentDTO> upload(@RequestParam("file") MultipartFile file,
                                                @RequestParam(required = false) UUID messageId,
                                                @RequestParam(required = false) UUID roomId,
                                                HttpExchange.Principal principal) {
        String username = principal != null ? principal.getName() : null;
        AttachmentDTO saved = attachmentService.uploadAttachment(file, messageId, roomId, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/message/{messageId}")
    public ResponseEntity<List<AttachmentDTO>> getByMessage(@PathVariable UUID messageId) {
        return ResponseEntity.ok(attachmentService.getAttachmentsByMessage(messageId));
    }

    @GetMapping("/room/{roomId}/images")
    public ResponseEntity<List<AttachmentDTO>> getImagesByRoom(@PathVariable UUID roomId) {
        return ResponseEntity.ok(attachmentService.getImagesByRoom(roomId));
    }

    @GetMapping("/type")
    public ResponseEntity<List<AttachmentDTO>> getByType(@RequestParam String mimeType) {
        return ResponseEntity.ok(attachmentService.getAttachmentsByType(mimeType));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        attachmentService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/message/{messageId}")
    public ResponseEntity<Void> deleteByMessage(@PathVariable UUID messageId) {
        attachmentService.deleteByMessageId(messageId);
        return ResponseEntity.noContent().build();
    }


/*    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        AttachmentDTO dto = attachmentService.getById(id);
        // security check - use service.canAccess in resource layer or annotation on controller method
        // here we assume can be called and controlled by @PreAuthorize at service layer if needed
        org.springframework.core.io.Resource resource = ((org.springframework.core.io.Resource) ((com.onlinechat.storage.FileStorageService) null)); // dummy to avoid compile in snippet
        // The actual file loading is done via service or FileStorageService; in controller call fileStorageService or create service method to return Resource.
        // For simplicity, below logic calls a separate endpoint in service. We'll modify: let AttachmentService provide loadResourceById
        throw new UnsupportedOperationException("Use AttachmentService.loadResourceById in your implementation or fetch storagePath and FileStorageService.loadAsResource(storagePath)");
    }*/


    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        Resource resource = attachmentService.loadAsResource(id);
        AttachmentDTO dto = attachmentService.getById(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + dto.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(dto.getFileType()))
                .body(resource);
    }


}
