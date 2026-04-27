package com.hrm.erp.modules.audit.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrm.erp.modules.audit.annotation.AuditLog; // Annotation - Keep import
// ❌ REMOVED: import com.hrm.erp.modules.audit.entity.AuditLog; // Entity - Causes collision
import com.hrm.erp.modules.audit.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Pointcut("@annotation(auditLog)")
    public void auditPointcut(AuditLog auditLog) {}

    @Around("@annotation(auditLog)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        long startTime = System.currentTimeMillis(); // ✅ Now used for execution time logging
        String status = "SUCCESS";
        String oldValue = null;
        String newValue = null;

        // 1. Extract User Context
        UUID userId = getCurrentUserId();
        String ipAddress = getClientIp();
        String userAgent = getUserAgent();

        try {
            // 2. Proceed with Method
            Object result = joinPoint.proceed();

            // 3. Capture New Value if configured
            if (auditLog.logResponse() && result != null) {
                newValue = sanitizeForLogging(objectMapper.writeValueAsString(result));
            }

            return result;
        } catch (Throwable ex) {
            status = "FAILURE";
            throw ex;
        } finally {
            // ✅ Calculate execution time
            long executionTime = System.currentTimeMillis() - startTime;
            log.debug("Audit method {} executed in {} ms", auditLog.action(), executionTime);

            // 4. Persist Audit Log
            try {
                // ✅ Use FULLY QUALIFIED NAME for Entity (avoids import collision)
                com.hrm.erp.modules.audit.entity.AuditLog logEntry = 
                    com.hrm.erp.modules.audit.entity.AuditLog.builder()
                        .userId(userId)
                        .action(auditLog.action())
                        .entityType(auditLog.entityType())
                        .oldValue(oldValue)
                        .newValue(newValue)
                        .ipAddress(ipAddress)
                        .userAgent(userAgent)
                        .status(status)
                        .build();
                
                auditLogService.logAction(logEntry);
            } catch (Exception e) {
                log.error("Failed to write audit log", e);
            }
        }
    }

    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() != null && !"anonymousUser".equals(auth.getPrincipal())) {
            String principal = auth.getName();
            try {
                return UUID.fromString(principal);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return null;
    }

    private String getClientIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String xfHeader = request.getHeader("X-Forwarded-For");
            if (xfHeader != null) {
                return xfHeader.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "UNKNOWN";
    }

    private String getUserAgent() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            return request.getHeader("User-Agent");
        }
        return "UNKNOWN";
    }

    private String sanitizeForLogging(String json) {
        if (json == null) return null;
        return json
                .replaceAll("(\"password\"\\s*:\\s*\")[^\"]*(\")", "$1****$2")
                .replaceAll("(\"salary\"\\s*:\\s*)[\\d.]+", "$1\"REDACTED\"")
                .replaceAll("(\"ssn\"\\s*:\\s*\")[^\"]*(\")", "$1***-**-****$2");
    }
}