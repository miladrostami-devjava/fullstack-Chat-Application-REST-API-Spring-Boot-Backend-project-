package com.onlinechat.logging;

import lombok.AllArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.*;

@Aspect
@Component
@AllArgsConstructor
public class ServiceLoggingAspect {

    @Around("@annotation(com.onlinechat.logging.LoggableService)")
    public Object logExecutationTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Map<String,String> methodInfo = log(joinPoint);
        try {
            Object result = joinPoint.proceed();
            endLog(result, methodInfo, start);
            return result;
        } catch (Exception ex) {
            ElkLogger.get().error("error in service {}", joinPoint.getSignature(), ex);
            throw ex;
        }
    }

    public Map<String,String> log(ProceedingJoinPoint joinPoint){
        String methodName= joinPoint.getSignature().getName();
        String className= joinPoint.getTarget().getClass().getName();
        String spanId = UUID.randomUUID().toString();

        MDC.put("duration","");
        MDC.put("methodName",methodName);
        MDC.put("className",className);
        MDC.put("traceId", UUID.randomUUID().toString());
        MDC.put("parentSpanId", MDC.get("spanId"));
        MDC.put("spanId", spanId);

        Map<String,String> info = new HashMap<>();
        info.put("methodName", methodName);
        info.put("className", className);
        info.put("spanId", spanId);

        ElkLogger.get().info("service started.");
        ElkLogger.get().debug("start service with request: {}", Arrays.toString(joinPoint.getArgs()));
        return info;
    }

    public void endLog(Object response, Map<String,String> methodInfo, long startTime){
        long duration = System.currentTimeMillis() - startTime;
        MDC.put("methodName",methodInfo.get("methodName"));
        MDC.put("className",methodInfo.get("className"));
        MDC.put("spanId",methodInfo.get("spanId"));
        MDC.put("duration", String.valueOf(duration));

        ElkLogger.get().info("end of service.");
        ElkLogger.get().debug("end of service with response: {}", response == null ? "" : response.toString());
    }
}
