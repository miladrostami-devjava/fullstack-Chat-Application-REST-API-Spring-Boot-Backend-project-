package com.onlinechat.controller;

import com.onlinechat.domain.dto.*;
import com.onlinechat.domain.model.enums.RoomType;
import com.onlinechat.service.ChatRoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class ChatRoomController {

    private final ChatRoomService roomService;

    @PostMapping
    public ResponseEntity<ChatRoomDTO> createRoom(@Valid @RequestBody CreateRoomDTO dto,
                                                  Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        ChatRoomDTO created = roomService.createRoom(dto, username);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping
    public ResponseEntity<Page<ChatRoomDTO>> listRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return ResponseEntity.ok(roomService.listRooms(pageable));
    }

    @GetMapping("/public")
    public ResponseEntity<List<ChatRoomDTO>> publicRooms() {
        return ResponseEntity.ok(roomService.findPublicRooms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatRoomDetailsDTO> getRoom(@PathVariable UUID id) {
        return ResponseEntity.ok(roomService.getRoomDetails(id));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<Void> join(@PathVariable UUID id, Authentication authentication) {
        String username = authentication.getName();
        roomService.joinRoom(id, username);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<Void> leave(@PathVariable UUID id, Authentication authentication) {
        String username = authentication.getName();
        roomService.leaveRoom(id, username);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ChatRoomDTO>> roomsForUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(roomService.getRoomsForUser(userId));
    }

    @GetMapping("/{id}/count")
    public ResponseEntity<Long> countParticipants(@PathVariable UUID id) {
        return ResponseEntity.ok(roomService.countParticipants(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable UUID id) {
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }
}
