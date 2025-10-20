package com.onlinechat.controller;

import com.onlinechat.domain.dto.UserSessionDTO;
import com.onlinechat.service.UserSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;


@Tag(name = "User Sessions", description = "Manage user WebSocket sessions")

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class UserSessionController {

    private final UserSessionService sessionService;


    @Operation(summary = "Create or update user session",
            description = "Creates a new WebSocket session or updates the last active time.")
    @PostMapping
    public ResponseEntity<UserSessionDTO> createOrUpdate(@RequestParam String sessionId,
                                                         @RequestParam UUID userId,
                                                         @RequestParam(required = false) UUID roomId) {
        return ResponseEntity.ok(sessionService.createOrUpdateSession(sessionId, userId, roomId));
    }

    @Operation(summary = "Delete session by ID",
            description = "Removes a user session from the system by its sessionId.")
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
