package com.onlinechat.controller;


import com.onlinechat.domain.dto.*;
import com.onlinechat.domain.model.enums.UserStatus;
import com.onlinechat.service.ChatUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/chat")
@RequiredArgsConstructor
public class ChatUserController {

    private final ChatUserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@Valid @RequestBody UserRegistrationDTO dto) {
        return ResponseEntity.ok(userService.registerUser(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<UserDTO> login(@Valid @RequestBody AuthRequestDTO dto) {
        return ResponseEntity.ok(userService.authenticateUser(dto));
    }

    @GetMapping
    public ResponseEntity<Page<UserDTO>> getAll(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> update(@PathVariable UUID id,
                                           @RequestBody UserRegistrationDTO dto) {
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active-since")
    public ResponseEntity<List<UserDTO>> getActiveUsersSince(@RequestParam("since") Instant since) {
        return ResponseEntity.ok(userService.findActiveUsersSince(since));
    }

    @GetMapping("/top-active")
    public ResponseEntity<List<UserDTO>> getTopActiveUsers() {
        return ResponseEntity.ok(userService.findTopActiveUsers());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable UUID id,
                                             @RequestParam UserStatus status) {
        userService.updateUserStatus(id, status);
        return ResponseEntity.noContent().build();
    }
}

