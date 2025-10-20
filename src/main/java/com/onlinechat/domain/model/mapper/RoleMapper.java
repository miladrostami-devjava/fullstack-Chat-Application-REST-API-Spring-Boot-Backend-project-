package com.onlinechat.domain.model.mapper;

import com.onlinechat.domain.dto.RoleResponse;
import com.onlinechat.domain.model.Permission;
import com.onlinechat.domain.model.Role;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleMapper {

    public RoleResponse toResponse(Role role) {
        Set<String> permissionNames = role.getPermissions()
                .stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());
        return new RoleResponse(role.getId(), role.getName(), role.getDescription(), permissionNames);
    }
}
