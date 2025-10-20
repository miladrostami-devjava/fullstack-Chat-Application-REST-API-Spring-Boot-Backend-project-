package com.onlinechat.service.roleservice;

import com.onlinechat.domain.dto.ChatUserRequest;
import com.onlinechat.domain.dto.ChatUserResponse;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.Role;
import com.onlinechat.domain.model.mapper.ChatUserMapper;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.RoleRepository;
import com.onlinechat.service.auditlog.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatUserService {

    private final ChatUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ChatUserMapper userMapper;
    private final AuditLogService auditLogService;

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ChatUserResponse createUserSimple(ChatUserRequest request) {
        ChatUser user = new ChatUser();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        if(request.getRoleIds() != null) {
            Set<Role> roles = roleRepository.findAllById(request.getRoleIds())
                    .stream().collect(Collectors.toSet());
            user.setRoles(roles);
        }

        return userMapper.toResponse(userRepository.save(user));
    }


    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ChatUserResponse createUser(ChatUserRequest request) {
        ChatUser user = new ChatUser();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        if(request.getRoleIds() != null) {
            Set<Role> roles = roleRepository.findAllById(request.getRoleIds())
                    .stream().collect(Collectors.toSet());
            user.setRoles(roles);
        }

        ChatUser savedUser = userRepository.save(user);

        // ثبت Audit
        auditLogService.logChange(
                "ChatUser",
                savedUser.getId(),
                "CREATE",
                null,
                savedUser,
                getCurrentUsername() // متد کمکی که نام کاربر جاری را می‌دهد
        );

        return userMapper.toResponse(savedUser);
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName(); // username یا principal
        }
        return "SYSTEM"; // اگر سیستم خودکار است یا کاربر نامشخص است
    }




    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<ChatUserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }



    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ChatUserResponse updateUser(UUID id, ChatUserRequest request) {
        ChatUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        if(request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if(request.getRoleIds() != null) {
            Set<Role> roles = roleRepository.findAllById(request.getRoleIds())
                    .stream().collect(Collectors.toSet());
            user.setRoles(roles);
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void deleteUser(UUID id) {
        userRepository.deleteById(id);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ChatUserResponse assignRoles(UUID userId, Set<UUID> roleIds) {
        ChatUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Set<Role> roles = roleRepository.findAllById(roleIds)
                .stream().collect(Collectors.toSet());
        user.getRoles().addAll(roles);
        return userMapper.toResponse(userRepository.save(user));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ChatUserResponse unassignRoles(UUID userId, Set<UUID> roleIds) {
        ChatUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Set<Role> roles = roleRepository.findAllById(roleIds)
                .stream().collect(Collectors.toSet());
        user.getRoles().removeAll(roles);
        return userMapper.toResponse(userRepository.save(user));
    }




}

