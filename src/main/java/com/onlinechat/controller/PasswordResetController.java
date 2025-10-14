package com.onlinechat.controller;


import com.onlinechat.domain.dto.PasswordResetRequestDTO;
import com.onlinechat.domain.dto.PasswordResetConfirmDTO;
import com.onlinechat.service.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/password")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @PostMapping("/request")
    public ResponseEntity<String> requestReset(@Valid @RequestBody PasswordResetRequestDTO dto) {
        passwordResetService.requestPasswordResetRateLimit(dto);
        return ResponseEntity.ok("Password reset token generated. Check console for the token (local).");
    }

    @PostMapping("/confirm")
    public ResponseEntity<String> confirmReset(@Valid @RequestBody PasswordResetConfirmDTO dto) {
        passwordResetService.confirmPasswordReset(dto);
        return ResponseEntity.ok("Password reset successful. You can now login with your new password.");
    }
}
