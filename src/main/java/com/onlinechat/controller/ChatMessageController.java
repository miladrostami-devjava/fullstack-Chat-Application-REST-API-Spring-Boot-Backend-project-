package com.onlinechat.controller;

import com.onlinechat.domain.dto.ChatMessageDTO;
import com.onlinechat.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms/{roomId}/messages")
@RequiredArgsConstructor
public class ChatMessageController {

    private final ChatMessageService messageService;

    @GetMapping
    public ResponseEntity<Page<ChatMessageDTO>> getMessages(
            @PathVariable UUID roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return ResponseEntity.ok(messageService.getMessages(roomId, pageable));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<ChatMessageDTO>> getRecent(@PathVariable UUID roomId,
                                                          @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(messageService.getRecentMessages(roomId, limit));
    }

    @PostMapping
    public ResponseEntity<ChatMessageDTO> postMessage(@PathVariable UUID roomId,
                                                      @Validated @RequestBody ChatMessageDTO dto,
                                                      Authentication authentication) {
        // senderUsername از authentication گرفته می‌شود (token باید username داشته باشد)
        String username = authentication.getName();
        dto.setRoomId(roomId);
        ChatMessageDTO sent = messageService.sendMessage(dto, username);
        return ResponseEntity.ok(sent);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteMessages(@PathVariable UUID roomId) {
        messageService.deleteMessagesByRoom(roomId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ChatMessageDTO>> search(@PathVariable UUID roomId,
                                                       @RequestParam String q,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return ResponseEntity.ok(messageService.searchInRoom(roomId, q, pageable));
    }

    @GetMapping("/last")
    public ResponseEntity<ChatMessageDTO> lastMessage(@PathVariable UUID roomId) {
        ChatMessageDTO last = messageService.getLastMessageInRoom(roomId);
        return last == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(last);
    }
}
