package com.onlinechat.service;


import com.onlinechat.domain.dto.*;
import com.onlinechat.domain.model.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ChatUserService {

    UserDTO registerUser(UserRegistrationDTO dto);

    UserDTO getUserById(UUID id);

    Page<UserDTO> getAllUsers(Pageable pageable);

    void deleteUser(UUID id);

    UserDTO updateUser(UUID id, UserRegistrationDTO updateDTO);

    List<UserDTO> findActiveUsersSince(Instant since);

    List<UserDTO> findTopActiveUsers();

    void updateUserStatus(UUID id, UserStatus status);

    UserDTO authenticateUser(AuthRequestDTO dto);
}
