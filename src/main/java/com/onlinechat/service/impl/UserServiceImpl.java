package com.onlinechat.service.impl;


import com.onlinechat.domain.dto.UserDTO;
import com.onlinechat.domain.dto.UserRegistrationDTO;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.enums.Role;
import com.onlinechat.domain.model.enums.UserStatus;
import com.onlinechat.domain.model.mapper.UserMapper;
import com.onlinechat.exception.ConflictException;
import com.onlinechat.exception.ResourceNotFoundException;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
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
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final ChatUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional
    @PreAuthorize("permitAll()")
    public UserDTO register(UserRegistrationDTO dto) {
        // validation basic (service-level)
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ConflictException("Username already taken");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered");
        }

        ChatUser user = userMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        com.onlinechat.domain.model.Role defaultRole = new com.onlinechat.domain.model.Role();
        defaultRole.setName("USER");
        user.setRoles(Set.of(defaultRole));
       // user.setRole(Role.USER);
        user.setStatus(UserStatus.OFFLINE);
        user.setLastActiveAt(Instant.now());
        ChatUser saved = userRepository.save(user);
        return userMapper.toDto(saved);
    }

    @Override
    @PreAuthorize("#id == principal.id or hasRole('ADMIN')")
    public UserDTO getById(UUID id) {
        ChatUser u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        return userMapper.toDto(u);
    }

    @Override
    @PreAuthorize("#username == principal.username or hasRole('ADMIN')")
    public UserDTO getByUsername(String username) {
        ChatUser u = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return userMapper.toDto(u);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public Page<UserDTO> search(String q, Pageable pageable) {
        Page<ChatUser> page = userRepository.searchByUsernameOrEmail(q, pageable);
        return page.map(userMapper::toDto);
    }

    @Override
    public List<UserDTO> findActiveSince(Instant since) {
        List<ChatUser> list = userRepository.findActiveUsersSince(since);
        return list.stream().map(userMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    @PreAuthorize("#userId == principal.id or hasRole('ADMIN')")
    public void updateStatus(UUID userId, UserStatus status) {
        // use repository modifying query (if exists) OR load entity
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found: " + userId);
        }
        userRepository.updateUserStatus(userId, status);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
