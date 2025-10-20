package com.onlinechat.exception;

/**
 * ⚠️ CustomException
 *
 * 🇬🇧 Custom runtime exception with error message and optional cause.
 * 🇮🇷 خطای سفارشی برای مدیریت پیام‌های خطا در سطح برنامه.
 */
public class CustomException extends RuntimeException {

    public CustomException(String message) {
        super(message);
    }

    public CustomException(String message, Throwable cause) {
        super(message, cause);
    }

    public CustomException(ApiResponse ar, Exception ex) {
        super(ar.getTraceId(),ex);
    }
}
