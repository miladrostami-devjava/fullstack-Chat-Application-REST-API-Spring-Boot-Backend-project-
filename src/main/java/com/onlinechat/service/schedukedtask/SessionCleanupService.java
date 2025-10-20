package com.onlinechat.service.schedukedtask;

import com.onlinechat.domain.model.UserSession;
import com.onlinechat.repository.UserSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;



/**
 * 🔹 SessionCleanupService
 *
 * 🇬🇧 ENGLISH:
 * -------------------------------------------------------------------------
 * This service is responsible for automatically cleaning up expired user sessions.
 * It runs as a background scheduled task using Spring's @Scheduled annotation.
 * The service executes every minute and removes all sessions whose
 * last activity time (lastActiveAt) is older than a defined threshold.
 *
 * This ensures that the system only keeps active sessions in the database,
 * improving performance and accuracy of "online users" detection.
 *
 * Key points:
 * - Runs automatically (no manual call needed)
 * - Uses @EnableScheduling to activate scheduling globally
 * - Depends on UserSessionRepository for data access
 * - Improves accuracy of user presence tracking
 * - Helps prevent database growth due to stale sessions
 *
 * -------------------------------------------------------------------------
 *
 * 🇮🇷 فارسی:
 * -------------------------------------------------------------------------
 * این سرویس وظیفه‌ی پاک‌سازی خودکار سشن‌های منقضی‌شده را بر عهده دارد.
 * با استفاده از قابلیت زمان‌بندی Spring (Annotation: @Scheduled) هر دقیقه اجرا می‌شود
 * و تمامی سشن‌هایی را که زمان آخرین فعالیتشان (lastActiveAt) قدیمی‌تر از
 * مقدار تعیین‌شده (مثلاً ۵ دقیقه) است، از دیتابیس حذف می‌کند.
 *
 * هدف از این سرویس:
 * - حفظ دیتابیس تمیز و سبک با حذف سشن‌های قدیمی
 * - افزایش دقت تشخیص کاربران آنلاین
 * - بهبود عملکرد سرویس‌های وابسته به وضعیت حضور (presence)
 *
 * نکات مهم:
 * - نیاز به فراخوانی دستی ندارد
 * - باید @EnableScheduling در کلاس اصلی پروژه فعال باشد
 * - برای تست می‌توان در دیتابیس رکوردهای قدیمی ایجاد و حذف خودکار را مشاهده کرد
 *
 * -------------------------------------------------------------------------
 *
 * @author Milad
 * @version 1.0
 * @see org.springframework.scheduling.annotation.Scheduled
 * @see com.onlinechat.repository.UserSessionRepository
 * @since 2025
 */


@Service
@RequiredArgsConstructor
@Slf4j
public class SessionCleanupService {

    private final UserSessionRepository userSessionRepository;

    // مقدار Threshold بر حسب دقیقه
    private static final long SESSION_TIMEOUT_MINUTES = 5;

    /**
     * این متد هر دقیقه اجرا می‌شود تا سشن‌های منقضی شده را حذف کند.
     */
    @Scheduled(fixedRate = 60000) // هر 60 ثانیه
    public void cleanExpiredSessions() {
       // Instant now = Instant.from(LocalDateTime.now());
        Instant threshold = Instant.now().minus(Duration.ofMinutes(SESSION_TIMEOUT_MINUTES));

        List<UserSession> expiredSessions = userSessionRepository.findByLastActiveAtBefore(threshold);

        if (!expiredSessions.isEmpty()) {
            log.info("🧹 Cleaning up {} expired sessions", expiredSessions.size());
            userSessionRepository.deleteAll(expiredSessions);
        }
    }
}
