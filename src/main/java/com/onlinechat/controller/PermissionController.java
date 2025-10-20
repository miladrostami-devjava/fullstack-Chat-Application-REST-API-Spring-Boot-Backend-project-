package com.onlinechat.controller;

import com.onlinechat.domain.dto.PermissionRequest;
import com.onlinechat.domain.dto.PermissionResponse;
import com.onlinechat.service.roleservice.PermissionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@Tag(name = "Permissions", description = "Manage permissions")
public class PermissionController {

    private final PermissionService permissionService;

    @PostMapping
    public PermissionResponse create(@RequestBody PermissionRequest request) {
        return permissionService.createPermission(request);
    }

    @GetMapping
    public List<PermissionResponse> getAll() {
        return permissionService.getAllPermissions();
    }

    @PutMapping("/{id}")
    public PermissionResponse update(@PathVariable UUID id, @RequestBody PermissionRequest request) {
        return permissionService.updatePermission(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        permissionService.deletePermission(id);
    }
}
