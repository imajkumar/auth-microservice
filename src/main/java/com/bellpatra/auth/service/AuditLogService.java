package com.bellpatra.auth.service;

import com.bellpatra.auth.entity.AuditLog;
import com.bellpatra.auth.entity.User;
import com.bellpatra.auth.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Audit Log Service
 * 
 * Handles audit logging for security and compliance
 * Tracks all authentication and authorization events
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Logs an audit event
     */
    public void logEvent(AuditLog.EventType eventType, AuditLog.EventCategory category, AuditLog.EventStatus status, 
                        String description, UUID userId, String ipAddress, String userAgent) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .eventType(eventType)
                    .category(category)
                    .status(status)
                    .description(description)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .timestamp(LocalDateTime.now())
                    .severity(determineSeverity(eventType, status))
                    .requiresAttention(determineRequiresAttention(eventType, status))
                    .build();

            if (userId != null) {
                // Set user if provided
                User user = new User();
                user.setId(userId);
                auditLog.setUser(user);
            }

            auditLogRepository.save(auditLog);
            log.debug("Audit event logged: {} - {}", eventType, description);

        } catch (Exception e) {
            log.error("Failed to log audit event: {}", e.getMessage(), e);
        }
    }

    /**
     * Logs a failed authentication event
     */
    public void logFailedAuthentication(String identifier, String reason, String ipAddress, 
                                      String userAgent) {
        logEvent(AuditLog.EventType.LOGIN_FAILURE, AuditLog.EventCategory.AUTHENTICATION, AuditLog.EventStatus.FAILURE, 
                "Failed authentication for: " + identifier + " - " + reason, 
                null, ipAddress, userAgent);
    }

    /**
     * Logs a security event
     */
    public void logSecurityEvent(AuditLog.EventType eventType, String description, UUID userId, 
                                String ipAddress, String userAgent, String details) {
        logEvent(eventType, AuditLog.EventCategory.SECURITY, AuditLog.EventStatus.SUCCESS, description, 
                userId, ipAddress, userAgent);
    }

    /**
     * Logs a suspicious activity event
     */
    public void logSuspiciousActivity(String description, UUID userId, String ipAddress, 
                                     String userAgent, String details) {
        logEvent(AuditLog.EventType.SUSPICIOUS_ACTIVITY, AuditLog.EventCategory.SECURITY, AuditLog.EventStatus.WARNING, 
                description, userId, ipAddress, userAgent);
    }

    /**
     * Logs a brute force attempt
     */
    public void logBruteForceAttempt(String identifier, String ipAddress, String userAgent) {
        logEvent(AuditLog.EventType.BRUTE_FORCE_ATTEMPT, AuditLog.EventCategory.SECURITY, AuditLog.EventStatus.WARNING, 
                "Brute force attempt detected for: " + identifier, 
                null, ipAddress, userAgent);
    }

    /**
     * Logs an unauthorized access attempt
     */
    public void logUnauthorizedAccess(String resource, String action, UUID userId, 
                                     String ipAddress, String userAgent) {
        logEvent(AuditLog.EventType.UNAUTHORIZED_ACCESS, AuditLog.EventCategory.SECURITY, AuditLog.EventStatus.WARNING, 
                "Unauthorized access attempt to: " + resource + " - " + action, 
                userId, ipAddress, userAgent);
    }

    /**
     * Logs a system event
     */
    public void logSystemEvent(AuditLog.EventType eventType, String description, String details) {
        logEvent(eventType, AuditLog.EventCategory.SYSTEM, AuditLog.EventStatus.SUCCESS, description, 
                null, null, null);
    }

    /**
     * Logs an error event
     */
    public void logErrorEvent(AuditLog.EventType eventType, String description, String errorMessage, 
                             String stackTrace) {
        AuditLog auditLog = AuditLog.builder()
                .eventType(eventType)
                .category(AuditLog.EventCategory.SYSTEM)
                .status(AuditLog.EventStatus.ERROR)
                .description(description)
                .errorMessage(errorMessage)
                .stackTrace(stackTrace)
                .timestamp(LocalDateTime.now())
                .severity(AuditLog.SeverityLevel.HIGH)
                .requiresAttention(true)
                .build();

        auditLogRepository.save(auditLog);
        log.error("Error event logged: {} - {}", eventType, description);
    }

    // ===========================================
    // Private Helper Methods
    // ===========================================

    private AuditLog.SeverityLevel determineSeverity(AuditLog.EventType eventType, AuditLog.EventStatus status) {
        if (status == AuditLog.EventStatus.ERROR) {
            return AuditLog.SeverityLevel.HIGH;
        }
        
        if (status == AuditLog.EventStatus.FAILURE) {
            return AuditLog.SeverityLevel.MEDIUM;
        }
        
        if (eventType == AuditLog.EventType.SUSPICIOUS_ACTIVITY || 
            eventType == AuditLog.EventType.BRUTE_FORCE_ATTEMPT || 
            eventType == AuditLog.EventType.UNAUTHORIZED_ACCESS) {
            return AuditLog.SeverityLevel.HIGH;
        }
        
        return AuditLog.SeverityLevel.INFO;
    }

    private Boolean determineRequiresAttention(AuditLog.EventType eventType, AuditLog.EventStatus status) {
        if (status == AuditLog.EventStatus.ERROR) {
            return true;
        }
        
        if (eventType == AuditLog.EventType.SUSPICIOUS_ACTIVITY || 
            eventType == AuditLog.EventType.BRUTE_FORCE_ATTEMPT || 
            eventType == AuditLog.EventType.UNAUTHORIZED_ACCESS ||
            eventType == AuditLog.EventType.ACCOUNT_COMPROMISED) {
            return true;
        }
        
        return false;
    }
}