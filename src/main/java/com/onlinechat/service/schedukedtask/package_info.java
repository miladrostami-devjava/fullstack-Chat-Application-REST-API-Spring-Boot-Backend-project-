

/**
 * 📦 Package: com.onlinechat.service.scheduled
 *
 * 🇬🇧 ENGLISH:
 * -------------------------------------------------------------------------
 * This package contains all scheduled (time-based) background services of the system.
 * These services are automatically executed by Spring's scheduling mechanism.
 *
 * Main purposes:
 * - Perform periodic maintenance tasks such as cleaning up old sessions,
 *   expiring tokens, or updating presence information.
 * - Improve performance and consistency by automating background operations.
 *
 * Requirements:
 * - The main application class (OnlineChatApplication) must have
 *   {@code @EnableScheduling} annotation enabled.
 * - Each service inside this package should be annotated with
 *   {@code @Service} and {@code @Scheduled} for execution timing.
 *
 * -------------------------------------------------------------------------
 *
 * 🇮🇷 فارسی:
 * -------------------------------------------------------------------------
 * این پکیج شامل تمام سرویس‌هایی است که به صورت زمان‌بندی‌شده در پس‌زمینه اجرا می‌شوند.
 * سرویس‌ها با استفاده از مکانیزم زمان‌بندی Spring (Annotation: @Scheduled)
 * به صورت خودکار در بازه‌های زمانی مشخص اجرا می‌شوند.
 *
 * اهداف:
 * - انجام عملیات نگهداری دوره‌ای مانند:
 *   🧹 حذف سشن‌های قدیمی کاربران،
 *   🔄 به‌روزرسانی وضعیت آنلاین بودن کاربران،
 *   🔐 پاک‌سازی توکن‌های منقضی‌شده.
 * - افزایش پایداری و عملکرد سیستم با خودکارسازی وظایف پس‌زمینه.
 *
 * پیش‌نیازها:
 * - باید در کلاس اصلی پروژه (@SpringBootApplication) از @EnableScheduling استفاده شود.
 * - تمام سرویس‌های این پکیج باید با @Service و @Scheduled تزئین شوند.
 *
 * -------------------------------------------------------------------------
 *
 * Example:
 * <pre>
 *     @Service
 *     public class SessionCleanupService {
 *         @Scheduled(fixedRate = 60000)
 *         public void cleanExpiredSessions() { ... }
 *     }
 * </pre>
 *
 * -------------------------------------------------------------------------
 *
 * @author Milad
 * @version 1.0
 * @since 2025
 */
