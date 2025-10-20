package com.onlinechat.exception;

import java.util.List;

/**
 * 🧱 API Error Model
 *
 * 🇬🇧 Represents an error block in the response.
 * 🇮🇷 مدل استاندارد برای نگهداری جزئیات خطا در خروجی API.
 */
public class ApiError {
    private String code;
    private String message;
    private List<String> details;

    public ApiError(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public ApiError(String code, String message, List<String> details) {
        this.code = code;
        this.message = message;
        this.details = details;
    }

    public String getCode() { return code; }
    public String getMessage() { return message; }
    public List<String> getDetails() { return details; }
}
