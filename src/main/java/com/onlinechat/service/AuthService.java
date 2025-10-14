package com.onlinechat.service;


import com.onlinechat.domain.dto.AuthRequestDTO;
import com.onlinechat.domain.dto.AuthResponseDTO;

public interface AuthService {
    AuthResponseDTO login(AuthRequestDTO request);
}

