package com.onlinechat.service.roleservice;

import com.onlinechat.domain.dto.RoleRequest;
import com.onlinechat.domain.dto.RoleResponse;
import com.onlinechat.domain.model.Permission;
import com.onlinechat.domain.model.Role;
import com.onlinechat.domain.model.mapper.RoleMapper;
import com.onlinechat.repository.PermissionRepository;
import com.onlinechat.repository.RoleRepository;
import com.onlinechat.service.auditlog.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RoleMapper roleMapper;
    private final AuditLogService auditLogService;

   /* @PreAuthorize("hasRole('SUPER_ADMIN')")
    public RoleResponse createRole(RoleRequest request) {
        Role role = new Role();
        role.setName(request.getName());
        role.setDescription(request.getDescription());

        Set<Permission> permissions = new HashSet<>();
        if(request.getPermissionIds() != null) {
            permissions = permissionRepository.findAllById(request.getPermissionIds())
                    .stream().collect(Collectors.toSet());
        }
        role.setPermissions(permissions);

        return roleMapper.toResponse(roleRepository.save(role));
    }*/


    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public RoleResponse createRole(RoleRequest request) {
        Role role = new Role();
        role.setName(request.getName());
        role.setDescription(request.getDescription());

        Set<Permission> permissions = new HashSet<>();
        if(request.getPermissionIds() != null) {
            permissions = permissionRepository.findAllById(request.getPermissionIds())
                    .stream().collect(Collectors.toSet());
        }
        role.setPermissions(permissions);

        Role savedRole = roleRepository.save(role);

        // Audit Log
        auditLogService.logChange(
                "Role",
                savedRole.getId(),
                "CREATE",
                null,
                savedRole,
                getCurrentUsername()
        );

        return roleMapper.toResponse(savedRole);
    }

    // کمکی برای نام کاربر جاری
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "SYSTEM";
    }


    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll()
                .stream()
                .map(roleMapper::toResponse)
                .toList();
    }


  /*  @PreAuthorize("hasRole('SUPER_ADMIN')")
    public RoleResponse updateRole(UUID id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        role.setName(request.getName());
        role.setDescription(request.getDescription());

        if(request.getPermissionIds() != null) {
            Set<Permission> permissions = permissionRepository.findAllById(request.getPermissionIds())
                    .stream()
                    .collect(Collectors.toSet());
            role.setPermissions(permissions);
        }

        return roleMapper.toResponse(roleRepository.save(role));
    }*/

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public RoleResponse updateRole(UUID id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        Role oldRole = new Role();
        BeanUtils.copyProperties(role, oldRole); // ذخیره حالت قبل برای Audit

        role.setName(request.getName());
        role.setDescription(request.getDescription());

        if(request.getPermissionIds() != null) {
            Set<Permission> permissions = permissionRepository.findAllById(request.getPermissionIds())
                    .stream().collect(Collectors.toSet());
            role.setPermissions(permissions);
        }

        Role savedRole = roleRepository.save(role);

        auditLogService.logChange(
                "Role",
                savedRole.getId(),
                "UPDATE",
                oldRole,
                savedRole,
                getCurrentUsername()
        );

        return roleMapper.toResponse(savedRole);
    }





  /*  @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void deleteRole(UUID id) {
        roleRepository.deleteById(id);
    }*/


    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void deleteRole(UUID id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        auditLogService.logChange(
                "Role",
                role.getId(),
                "DELETE",
                role,
                null,
                getCurrentUsername()
        );

        roleRepository.deleteById(id);
    }



   /* @PreAuthorize("hasRole('SUPER_ADMIN')")
    public RoleResponse assignPermissions(UUID roleId, Set<UUID> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        Set<Permission> permissions = permissionRepository.findAllById(permissionIds)
                .stream().collect(Collectors.toSet());
        role.getPermissions().addAll(permissions);
        return roleMapper.toResponse(roleRepository.save(role));
    }*/


    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public RoleResponse assignPermissions(UUID roleId, Set<UUID> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        Role oldRole = new Role();
        BeanUtils.copyProperties(role, oldRole);

        Set<Permission> permissions = permissionRepository.findAllById(permissionIds)
                .stream().collect(Collectors.toSet());
        role.getPermissions().addAll(permissions);

        Role savedRole = roleRepository.save(role);

        auditLogService.logChange(
                "Role",
                savedRole.getId(),
                "ASSIGN_PERMISSION",
                oldRole,
                savedRole,
                getCurrentUsername()
        );

        return roleMapper.toResponse(savedRole);
    }



/*    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public RoleResponse unassignPermissions(UUID roleId, Set<UUID> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        Set<Permission> permissions = permissionRepository.findAllById(permissionIds)
                .stream().collect(Collectors.toSet());
        role.getPermissions().removeAll(permissions);
        return roleMapper.toResponse(roleRepository.save(role));
    }*/

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public RoleResponse unassignPermissions(UUID roleId, Set<UUID> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        Role oldRole = new Role();
        BeanUtils.copyProperties(role, oldRole);

        Set<Permission> permissions = permissionRepository.findAllById(permissionIds)
                .stream().collect(Collectors.toSet());
        role.getPermissions().removeAll(permissions);

        Role savedRole = roleRepository.save(role);

        auditLogService.logChange(
                "Role",
                savedRole.getId(),
                "UNASSIGN_PERMISSION",
                oldRole,
                savedRole,
                getCurrentUsername()
        );

        return roleMapper.toResponse(savedRole);
    }






}

