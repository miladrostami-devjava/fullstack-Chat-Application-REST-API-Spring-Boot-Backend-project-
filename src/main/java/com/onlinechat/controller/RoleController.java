package com.onlinechat.controller;

import com.onlinechat.domain.dto.RoleRequest;
import com.onlinechat.domain.dto.RoleResponse;
import com.onlinechat.service.roleservice.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "Manage roles and permissions")
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "Create a new role")
    @PostMapping
    public RoleResponse createRole(@RequestBody RoleRequest request) {
        return roleService.createRole(request);
    }

    @Operation(summary = "Get all roles")
    @GetMapping
    public List<RoleResponse> getAllRoles() {
        return roleService.getAllRoles();
    }


    @PutMapping("/{id}")
    public RoleResponse update(@PathVariable UUID id, @RequestBody RoleRequest request) {
        return roleService.updateRole(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        roleService.deleteRole(id);
    }

    @PostMapping("/{id}/assign-permissions")
    public RoleResponse assignPermissions(@PathVariable UUID id, @RequestBody Set<UUID> permissionIds) {
        return roleService.assignPermissions(id, permissionIds);
    }

    @PostMapping("/{id}/unassign-permissions")
    public RoleResponse unassignPermissions(@PathVariable UUID id, @RequestBody Set<UUID> permissionIds) {
        return roleService.unassignPermissions(id, permissionIds);
    }





}
