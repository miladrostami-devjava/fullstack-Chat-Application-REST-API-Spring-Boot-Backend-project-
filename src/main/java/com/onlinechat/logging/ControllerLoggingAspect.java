package com.onlinechat.logging;

import com.onlinechat.exception.ApiResponse;
import com.onlinechat.exception.CustomException;
import lombok.AllArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.*;

@Aspect
@Component
@AllArgsConstructor
public class ControllerLoggingAspect {

    // pointcut برای تمام کنترلرهای پروژه (پکیج پایه شما)
    @Around("within(com.onlinechat..controller..*)")
    public Object logController(ProceedingJoinPoint joinPoint) throws Throwable {
        Map<String, String> methodInfo = log(joinPoint);
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            // اگر کنترلر خروجی ApiResponse دارد آن را تکمیل می‌کنیم
            if (result instanceof ApiResponse) {
                endLog(joinPoint, (ApiResponse) result, methodInfo, start);
            } else {
                // فقط لاگ پایان
                endLog(joinPoint, null, methodInfo, start);
            }
            return result;
        } catch (Exception ex) {
            // تبدیل Exception -> ApiResponse و rethrow به صورت CustomException
            List<BusinessError> errors = getErrorMessage(ex);
            ApiResponse ar = new ApiResponse();
            ar.setBusinessErrors(errors);
            ElkLogger.get().error("error in controller: " + joinPoint.getSignature(), ex);
            endLog(joinPoint, ar, methodInfo, start);
            throw new CustomException(ar, ex);
        }
    }

    private Map<String, String> log(ProceedingJoinPoint joinPoint) {
        Map<String, String> methodInfo = new HashMap<>();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getName();
        String spanId = UUID.randomUUID().toString();

        MDC.put("duration", "");
        MDC.put("methodName", methodName);
        MDC.put("className", className);
        MDC.put("traceId", getTraceIdFromHeaderOrNew());
        MDC.put("parentSpanId", getFromHeader("span-id"));
        MDC.put("spanId", spanId);
        MDC.put("host", getFromHeader("host"));

        methodInfo.put("methodName", methodName);
        methodInfo.put("className", className);
        methodInfo.put("spanId", spanId);

        ElkLogger.get().info("Controller " + className + " started.");
        ElkLogger.get().debug("start Controller with request: {}", Arrays.toString(joinPoint.getArgs()));
        return methodInfo;
    }

  /*  private void endLog(ProceedingJoinPoint joinPoint, ApiResponse  result, Map<String, String> methodInfo, long startTime) {
        long duration = System.currentTimeMillis() - startTime;
        MDC.put("methodName", methodInfo.get("methodName"));
        MDC.put("className", methodInfo.get("className"));
        MDC.put("spanId", methodInfo.get("spanId"));
        MDC.put("duration", String.valueOf(duration));

        if (result != null) {
            result.setTrace(duration + " ms");
            result.setTraceId(MDC.get("traceId"));
        }

        ElkLogger.get().info("end of controller " + methodInfo.get("className") + " with traceId:" + MDC.get("traceId"));

        if (result != null && !result.getBusinessErrors().isEmpty() && !result.getBusinessErrors().isEmpty()) {
            for (BusinessError e : result.getBusinessErrors()) {
                MDC.put("errorCode", e.getCode());
                MDC.put("errorMessage", e.getMessage());
            }
            ElkLogger.get().error("end of controller " + methodInfo.get("className") + " with error!");
        }

        ElkLogger.get().debug("end of controller " + methodInfo.get("className") + " with response: {}", result);
    }*/


    private void endLog(ProceedingJoinPoint joinPoint, ApiResponse result, Map<String, String> methodInfo, long startTime) {
        long duration = System.currentTimeMillis() - startTime;
        MDC.put("methodName", safeGet(methodInfo, "methodName"));
        MDC.put("className", safeGet(methodInfo, "className"));
        MDC.put("spanId", safeGet(methodInfo, "spanId"));
        MDC.put("duration", String.valueOf(duration));

        if (result != null) {
            result.setTrace(duration + " ms");
            result.setTraceId(MDC.get("traceId"));
        }

        ElkLogger.get().info("end of controller " + safeGet(methodInfo, "className") + " with traceId:" + MDC.get("traceId"));

        if (result != null && result.getBusinessErrors() != null && !result.getBusinessErrors().isEmpty()) {
            // روش امن: iterate به عنوان Object و cast بعد از چک instanceof
            for (Object o : result.getBusinessErrors()) {
                if (o instanceof BusinessError) {
                    BusinessError e = (BusinessError) o;
                    MDC.put("errorCode", nonNull(e.getCode()));
                    MDC.put("errorMessage", nonNull(e.getMessage()));
                } else {
                    // fallback: stringify
                    MDC.put("errorMessage", String.valueOf(o));
                }
            }
            ElkLogger.get().error("end of controller " + safeGet(methodInfo, "className") + " with error!");
        }

        ElkLogger.get().debug("end of controller " + safeGet(methodInfo, "className") + " with response: {}", result);

        // optional: clear MDC keys you set (avoid leaking MDC between threads/requests)
        MDC.remove("methodName");
        MDC.remove("className");
        MDC.remove("spanId");
        MDC.remove("duration");
        MDC.remove("errorCode");
        MDC.remove("errorMessage");
    }
    private String safeGet(Map<String,String> m, String k) {
        return (m != null && m.get(k) != null) ? m.get(k) : "";
    }
    private String nonNull(String s) { return s == null ? "" : s; }




    private List<BusinessError> getErrorMessage(Exception ex) {
        List<BusinessError> messages = new ArrayList<>();
        if (ex.getMessage() != null) {
            String[] msg = ex.getMessage().split(",");
            List<BusinessError> mf = MessageFactory.get(msg);
            if (mf != null && !mf.isEmpty()) return mf;
            messages.add(new BusinessError("ERR", ex.getMessage(), null));
        }
        // optionally add stacktrace details if needed
        return messages;
    }

    private String getFromHeader(String key) {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;
            return attrs.getRequest().getHeader(key);
        } catch (Exception e) {
            return null;
        }
    }

    private String getTraceIdFromHeaderOrNew() {
        String t = getFromHeader("trace-id");
        return t == null ? UUID.randomUUID().toString() : t;
    }
}
