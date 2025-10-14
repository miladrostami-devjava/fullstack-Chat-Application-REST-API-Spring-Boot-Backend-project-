package com.onlinechat.controller;


import com.onlinechat.domain.dto.AuthRequestDTO;
import com.onlinechat.domain.dto.AuthResponseDTO;
import com.onlinechat.domain.dto.UserRegistrationDTO;
import com.onlinechat.domain.dto.UserDTO;
import com.onlinechat.service.AuthService;
import com.onlinechat.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@Valid @RequestBody UserRegistrationDTO dto) {
        UserDTO user = userService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
        AuthResponseDTO resp = authService.login(request);
        return ResponseEntity.ok(resp);
    }
}
