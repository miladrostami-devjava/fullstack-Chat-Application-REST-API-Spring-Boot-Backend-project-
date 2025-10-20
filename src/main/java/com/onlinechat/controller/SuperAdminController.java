package com.onlinechat.controller;


import com.onlinechat.domain.dto.ChatUserRequest;
import com.onlinechat.domain.dto.ChatUserResponse;
import com.onlinechat.service.roleservice.ChatUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/super_admin/users")
@RequiredArgsConstructor
@Tag(name = "Chat Users", description = "Manage chat users (SUPER_ADMIN only)")
public class SuperAdminController {
    private final ChatUserService chatUserService;

    // ایجاد کاربر جدید
    @Operation(summary = "Create a new user")
    @PostMapping
    public ChatUserResponse createUser(@RequestBody ChatUserRequest request) {
        return chatUserService.createUser(request);
    }

    // دریافت همه کاربران
    @Operation(summary = "Get all users")
    @GetMapping
    public List<ChatUserResponse> getAllUsers() {
        return chatUserService.getAllUsers();
    }

    // بروزرسانی کاربر
    @Operation(summary = "Update a user")
    @PutMapping("/{id}")
    public ChatUserResponse updateUser(@PathVariable UUID id, @RequestBody ChatUserRequest request) {
        return chatUserService.updateUser(id, request);
    }

    // حذف کاربر
    @Operation(summary = "Delete a user")
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable UUID id) {
        chatUserService.deleteUser(id);
    }

    // اختصاص نقش به کاربر
    @Operation(summary = "Assign roles to a user")
    @PostMapping("/{id}/assign-roles")
    public ChatUserResponse assignRoles(@PathVariable UUID id, @RequestBody Set<UUID> roleIds) {
        return chatUserService.assignRoles(id, roleIds);
    }

    // حذف نقش از کاربر
    @Operation(summary = "Unassign roles from a user")
    @PostMapping("/{id}/unassign-roles")
    public ChatUserResponse unassignRoles(@PathVariable UUID id, @RequestBody Set<UUID> roleIds) {
        return chatUserService.unassignRoles(id, roleIds);
    }
}