package com.onlinechat.service.impl;


import com.onlinechat.domain.dto.*;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.Role;
import com.onlinechat.domain.model.enums.UserStatus;
import com.onlinechat.domain.model.mapper.UserMapper;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.RoleRepository;
import com.onlinechat.service.ChatUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatUserServiceImpl implements ChatUserService {

    private final ChatUserRepository userRepository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;


    @Override
    public UserDTO registerUser(UserRegistrationDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername()))
            throw new IllegalArgumentException("Username already exists");
        if (userRepository.existsByEmail(dto.getEmail()))
            throw new IllegalArgumentException("Email already exists");

        ChatUser user = UserMapper.toEntityManual(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        Role userRole = roleRepository.findByName("USER").orElseThrow(()-> new RuntimeException("Default USER role not found"));
        user.setRoles(Set.of(userRole));
        user.setStatus(UserStatus.OFFLINE);
        user.setLastActiveAt(Instant.now());

        ChatUser saved = userRepository.save(user);
        return mapper.toDto(saved);
    }

    @Override
    public UserDTO getUserById(UUID id) {
        return userRepository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Override
    public Page<UserDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(mapper::toDto);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id))
            throw new IllegalArgumentException("User not found");
        userRepository.deleteById(id);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    public UserDTO updateUser(UUID id, UserRegistrationDTO updateDTO) {
        ChatUser user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        mapper.updateEntity(updateDTO, user);
        ChatUser updated = userRepository.save(user);
        return mapper.toDto(updated);
    }

    @Override
    public List<UserDTO> findActiveUsersSince(Instant since) {
        return userRepository.findActiveUsersSince(since)
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> findTopActiveUsers() {
        return userRepository.findTopActiveUsersByMessageCount()
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("hasAuthority('USER_WRITE') or hasRole('SUPER_ADMIN')")
    public void updateUserStatus(UUID id, UserStatus status) {
        userRepository.updateUserStatus(id, status);
    }

    @Override
    public UserDTO authenticateUser(AuthRequestDTO dto) {
        ChatUser user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword()))
            throw new IllegalArgumentException("Invalid username or password");

        user.setStatus(UserStatus.ONLINE);
        user.setLastActiveAt(Instant.now());
        userRepository.save(user);

        return mapper.toDto(user);
    }
}

