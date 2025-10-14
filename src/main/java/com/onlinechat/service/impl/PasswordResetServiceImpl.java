package com.onlinechat.service.impl;


import com.onlinechat.domain.model.ChatUser;
import com.onlinechat.domain.model.PasswordResetRequest;
import com.onlinechat.domain.model.PasswordResetToken;
import com.onlinechat.repository.ChatUserRepository;
import com.onlinechat.repository.PasswordResetRequestRepository;
import com.onlinechat.repository.PasswordResetTokenRepository;
import com.onlinechat.domain.dto.PasswordResetRequestDTO;
import com.onlinechat.domain.dto.PasswordResetConfirmDTO;
import com.onlinechat.service.PasswordResetService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final ChatUserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetRequestRepository resetRequestRepository;

    private static final long EXPIRATION_SECONDS = 15 * 60; // 15 دقیقه

    @Override
    @Transactional
    public void requestPasswordReset(PasswordResetRequestDTO dto) {
        Optional<ChatUser> userOpt = userRepository.findByEmail(dto.getEmailOrPhone());
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByPhoneNumber(dto.getEmailOrPhone());
        }
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found with email or phone");
        }

        ChatUser user = userOpt.get();

        // پاک کردن توکن‌های قبلی
        tokenRepository.deleteByUser(user);

        // ایجاد توکن جدید
        String tokenStr = UUID.randomUUID().toString();
        PasswordResetToken token = PasswordResetToken.builder()
                .user(user)
                .token(tokenStr)
                .used(false)
                .expiration(Instant.now().plusSeconds(EXPIRATION_SECONDS))
                .build();

        tokenRepository.save(token);

        // لوکال: ذخیره یا نمایش توکن برای تست (می‌توانیم در کنسول چاپ کنیم)
        System.out.println("Password reset token for user " + user.getUsername() + ": " + tokenStr);
    }

    @Override
    @Transactional
    public void confirmPasswordReset(PasswordResetConfirmDTO dto) {
        PasswordResetToken token = tokenRepository.findByToken(dto.getToken())
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));

        if (token.isUsed()) {
            throw new IllegalArgumentException("Token already used");
        }

        if (token.getExpiration().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Token expired");
        }

        // تغییر رمز عبور
        ChatUser user = token.getUser();
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        token.setUsed(true);

        userRepository.save(user);
        tokenRepository.save(token);

        System.out.println("Password successfully reset for user: " + user.getUsername());
    }


/*

    @Override
    @Transactional
    public void requestPasswordResetRateLimit(PasswordResetRequestDTO dto) {
        String emailOrPhone = dto.getEmailOrPhone();

        // بررسی تعداد درخواست‌ها در ۱۵ دقیقه گذشته
        Instant windowStart = Instant.now().minusSeconds(900); // 15 دقیقه
        List<PasswordResetRequest> recentRequests = resetRequestRepository
                .findByEmailOrPhoneAndRequestAtAfter(emailOrPhone, windowStart);

        if (recentRequests.size() >= 3) { // محدودیت: حداکثر 3 درخواست در 15 دقیقه
            throw new IllegalArgumentException("Too many password reset requests. Please try again later.");
        }

        Optional<ChatUser> userOpt = userRepository.findByEmail(emailOrPhone);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByPhoneNumber(emailOrPhone);
        }
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found with email or phone");
        }

        ChatUser user = userOpt.get();

        // ثبت درخواست برای Rate Limiting
        resetRequestRepository.save(
                PasswordResetRequest.builder()
                        .emailOrPhone(emailOrPhone)
                        .requestAt(Instant.now())
                        .build()
        );

        // پاک کردن توکن‌های قبلی
        tokenRepository.deleteByUser(user);

        // ایجاد توکن جدید
        String tokenStr = UUID.randomUUID().toString();
        PasswordResetToken token = PasswordResetToken.builder()
                .user(user)
                .token(tokenStr)
                .used(false)
                .expiration(Instant.now().plusSeconds(EXPIRATION_SECONDS))
                .build();

        tokenRepository.save(token);

        // لوکال: نمایش توکن برای تست
        System.out.println("Password reset token for user " + user.getUsername() + ": " + tokenStr);
    }
*/

    @Override
    @Transactional
    public void requestPasswordResetRateLimit(PasswordResetRequestDTO dto) {
        String emailOrPhone = dto.getEmailOrPhone();

        // بررسی اینکه آیا ورودی ایمیل است یا شماره تلفن
        boolean isEmail = emailOrPhone.contains("@");

        // زمان شروع بازه ۱۵ دقیقه‌ای
        Instant windowStart = Instant.now().minusSeconds(900);

        // اگر ایمیل است، پارامتر اول را مقدار دهی و دوم را null می‌گذاریم، برعکس اگر شماره تلفن است
        String email = isEmail ? emailOrPhone : null;
        String phone = isEmail ? null : emailOrPhone;

        // فراخوانی متد جدید repository
        List<PasswordResetRequest> recentRequests = resetRequestRepository
                .findByEmailOrPhoneAndRequestAtAfter(email, phone, windowStart);

        if (recentRequests.size() >= 3) {
            throw new IllegalArgumentException("Too many password reset requests. Please try again later.");
        }

        // یافتن کاربر بر اساس ایمیل یا شماره
        Optional<ChatUser> userOpt = isEmail
                ? userRepository.findByEmail(emailOrPhone)
                : userRepository.findByPhoneNumber(emailOrPhone);

        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found with email or phone");
        }

        ChatUser user = userOpt.get();

        // ذخیره درخواست جدید برای Rate Limiting
        resetRequestRepository.save(
                PasswordResetRequest.builder()
                        .email(email)
                        .phone(phone)
                        .requestAt(Instant.now())
                        .build()
        );

        // حذف توکن‌های قبلی
        tokenRepository.deleteByUser(user);

        // ساخت توکن جدید
        String tokenStr = UUID.randomUUID().toString();
        PasswordResetToken token = PasswordResetToken.builder()
                .user(user)
                .token(tokenStr)
                .used(false)
                .expiration(Instant.now().plusSeconds(EXPIRATION_SECONDS))
                .build();

        tokenRepository.save(token);

        // فقط برای تست در محیط لوکال
        System.out.println("Password reset token for user " + user.getUsername() + ": " + tokenStr);
    }


}
