package com.onlinechat.service.roleservice;

import com.onlinechat.domain.dto.PermissionRequest;
import com.onlinechat.domain.dto.PermissionResponse;
import com.onlinechat.domain.model.Permission;
import com.onlinechat.repository.PermissionRepository;
import com.onlinechat.security.util.RoleCheckerUtil;
import com.onlinechat.service.auditlog.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final AuditLogService auditLogService;
    private final RoleCheckerUtil roleCheckerUtil;



    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "SYSTEM";
    }


    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public PermissionResponse createPermission(PermissionRequest request) {

        roleCheckerUtil.validateRoleDirect("SUPER_ADMIN");

        Permission permission = new Permission();
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());

        Permission savedPermission = permissionRepository.save(permission);

        auditLogService.logChange(
                "Permission",
                savedPermission.getId(),
                "CREATE",
                null,
                savedPermission,
                getCurrentUsername()
        );

        return toResponse(savedPermission);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public PermissionResponse updatePermission(UUID id, PermissionRequest request) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        Permission oldPermission = new Permission();
        BeanUtils.copyProperties(permission, oldPermission);

        permission.setName(request.getName());
        permission.setDescription(request.getDescription());

        Permission savedPermission = permissionRepository.save(permission);

        auditLogService.logChange(
                "Permission",
                savedPermission.getId(),
                "UPDATE",
                oldPermission,
                savedPermission,
                getCurrentUsername()
        );

        return toResponse(savedPermission);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void deletePermission(UUID id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        auditLogService.logChange(
                "Permission",
                permission.getId(),
                "DELETE",
                permission,
                null,
                getCurrentUsername()
        );

        permissionRepository.deleteById(id);
    }





/*

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public PermissionResponse createPermission(PermissionRequest request) {
        Permission permission = new Permission();
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        return toResponse(permissionRepository.save(permission));
    }
*/

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<PermissionResponse> getAllPermissions() {
        return permissionRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

  /*  @PreAuthorize("hasRole('SUPER_ADMIN')")
    public PermissionResponse updatePermission(UUID id, PermissionRequest request) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        return toResponse(permissionRepository.save(permission));
    }*/

  /*  @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void deletePermission(UUID id) {
        permissionRepository.deleteById(id);
    }
*/
    private PermissionResponse toResponse(Permission permission) {
        return new PermissionResponse(permission.getId(), permission.getName(), permission.getDescription());
    }
}

