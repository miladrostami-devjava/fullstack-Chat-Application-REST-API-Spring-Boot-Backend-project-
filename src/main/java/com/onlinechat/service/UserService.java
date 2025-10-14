package com.onlinechat.service;


import com.onlinechat.domain.dto.UserDTO;
import com.onlinechat.domain.dto.UserRegistrationDTO;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface UserService {

    UserDTO register(UserRegistrationDTO dto);

    UserDTO getById(UUID id);

    UserDTO getByUsername(String username);

    Page<UserDTO> search(String q, Pageable pageable);

    List<UserDTO> findActiveSince(Instant since);

    void updateStatus(UUID userId, UserStatus status);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}

