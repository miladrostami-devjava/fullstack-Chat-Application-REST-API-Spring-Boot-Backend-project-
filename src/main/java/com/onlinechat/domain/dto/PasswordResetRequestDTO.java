package com.onlinechat.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PasswordResetRequestDTO {
    @NotBlank
    private String emailOrPhone; // کاربر می‌تواند ایمیل یا شماره موبایل بدهد
}

