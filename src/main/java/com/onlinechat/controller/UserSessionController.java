package com.onlinechat.controller;

import com.onlinechat.domain.dto.UserSessionDTO;
import com.onlinechat.service.UserSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class UserSessionController {

    private final UserSessionService sessionService;

    @PostMapping
    public ResponseEntity<UserSessionDTO> createOrUpdate(@RequestParam String sessionId,
                                                         @RequestParam UUID userId,
                                                         @RequestParam(required = false) UUID roomId) {
        return ResponseEntity.ok(sessionService.createOrUpdateSession(sessionId, userId, roomId));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> delete(@PathVariable String sessionId) {
        sessionService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserSessionDTO>> getByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(sessionService.getSessionsByUser(userId));
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<UserSessionDTO>> getByRoom(@PathVariable UUID roomId) {
        return ResponseEntity.ok(sessionService.getSessionsByRoom(roomId));
    }

    @GetMapping("/active-since")
    public ResponseEntity<List<UserSessionDTO>> getActiveSince(@RequestParam Instant since) {
        return ResponseEntity.ok(sessionService.getActiveSessionsSince(since));
    }
}
