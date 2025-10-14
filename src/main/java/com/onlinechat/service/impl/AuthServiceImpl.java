package com.onlinechat.service.impl;


import com.onlinechat.domain.dto.AuthRequestDTO;
import com.onlinechat.domain.dto.AuthResponseDTO;
import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.exception.BadRequestException;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.security.jwt.JwtTokenProvider;
import com.onlinechat.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ChatUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public AuthResponseDTO login(AuthRequestDTO request) {
        ChatUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid username or password");
        }

        String token = jwtTokenProvider.generateToken(user.getUsername());
        return AuthResponseDTO.builder()
                .username(user.getUsername())
                .token(token)
                .build();
    }
}
