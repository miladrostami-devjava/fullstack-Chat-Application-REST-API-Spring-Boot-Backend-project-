package com.onlinechat.controller;


import com.onlinechat.domain.dto.UserDTO;
import com.onlinechat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/user/{id}")
    public ResponseEntity<UserDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @GetMapping("/by-username/{username}")
    public ResponseEntity<UserDTO> getByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getByUsername(username));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<UserDTO>> search(@RequestParam String q,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        Pageable p = PageRequest.of(page, size, Sort.by("username").ascending());
        return ResponseEntity.ok(userService.search(q, p));
    }

    @GetMapping("/user/active-since")
    public ResponseEntity<List<UserDTO>> activeSince(@RequestParam long sinceEpochMillis) {
        Instant since = Instant.ofEpochMilli(sinceEpochMillis);
        return ResponseEntity.ok(userService.findActiveSince(since));
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable UUID id, @RequestParam String status) {
        userService.updateStatus(id, com.onlinechat.domain.model.enums.UserStatus.valueOf(status));
        return ResponseEntity.noContent().build();
    }
}
