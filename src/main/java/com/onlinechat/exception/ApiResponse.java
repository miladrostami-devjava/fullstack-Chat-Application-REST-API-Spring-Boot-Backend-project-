package com.onlinechat.exception;

import com.onlinechat.logging.BusinessError;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 🌐 Standard API Response
 *
 * 🇬🇧 Unified response model for all REST endpoints.
 * 🇮🇷 مدل استاندارد پاسخ‌دهی برای تمام APIهای پروژه چت.
 */
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private List<ApiError> errors;
    private String traceId;
    private LocalDateTime timestamp;
    private List<BusinessError> businessErrors = new ArrayList<>();
    private List<String> relatedLinks = new ArrayList<>();
    private String trace;
    private Object result;


    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.data = data;
        return response;
    }

    public static <T> ApiResponse<T> failure(String code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.errors = List.of(new ApiError(code, message));
        return response;
    }

    public boolean isSuccess() { return success; }
    public T getData() { return data; }
    public List<ApiError> getErrors() { return errors; }
    public String getTraceId() { return traceId; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }



    public static ApiResponse of(Object result) {
     ApiResponse r = new ApiResponse();
        r.setResult(result);
        return r;
    }

    public static ApiResponse withError(String code, String message) {
        ApiResponse r = new ApiResponse();
        r.getBusinessErrors().add(new BusinessError(code, message, null));
        return r;
    }

    public void setError(String code, String message) {
        this.businessErrors.add(new BusinessError(code, message, null));
    }


    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public List<BusinessError> getBusinessErrors() {
        return businessErrors;
    }

    public void setBusinessErrors(List<BusinessError> businessErrors) {
        this.businessErrors = businessErrors;
    }

    public String getTrace() {
        return trace;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
}



