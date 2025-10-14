package com.onlinechat.service;


import com.onlinechat.domain.dto.PasswordResetRequestDTO;
import com.onlinechat.domain.dto.PasswordResetConfirmDTO;
import jakarta.transaction.Transactional;

public interface PasswordResetService {

    void requestPasswordReset(PasswordResetRequestDTO dto);

    void confirmPasswordReset(PasswordResetConfirmDTO dto);

    @Transactional
    void requestPasswordResetRateLimit(PasswordResetRequestDTO dto);
}
