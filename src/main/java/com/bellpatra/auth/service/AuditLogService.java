package com.bellpatra.auth.service;

import com.bellpatra.auth.entity.AuditLog;
import com.bellpatra.auth.entity.User;
import com.bellpatra.auth.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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
    public void logEvent(EventType eventType, EventCategory category, EventStatus status, 
                        String description, Long userId, String ipAddress, String userAgent) {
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
     * Logs an audit event with additional details
     */
    public void logEvent(EventType eventType, EventCategory category, EventStatus status, 
                        String description, Long userId, String ipAddress, String userAgent,
                        String deviceId, String sessionId, String requestId, String resource, 
                        String action, String result, String errorMessage, String errorCode) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .eventType(eventType)
                    .category(category)
                    .status(status)
                    .description(description)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .deviceId(deviceId)
                    .sessionId(sessionId)
                    .requestId(requestId)
                    .resource(resource)
                    .action(action)
                    .result(result)
                    .errorMessage(errorMessage)
                    .errorCode(errorCode)
                    .timestamp(LocalDateTime.now())
                    .severity(determineSeverity(eventType, status))
                    .requiresAttention(determineRequiresAttention(eventType, status))
                    .build();

            if (userId != null) {
                User user = new User();
                user.setId(userId);
                auditLog.setUser(user);
            }

            auditLogRepository.save(auditLog);
            log.debug("Audit event logged with details: {} - {}", eventType, description);

        } catch (Exception e) {
            log.error("Failed to log audit event with details: {}", e.getMessage(), e);
        }
    }

    /**
     * Logs a security event
     */
    public void logSecurityEvent(EventType eventType, String description, Long userId, 
                                String ipAddress, String userAgent, String details) {
        logEvent(eventType, EventCategory.SECURITY, EventStatus.SUCCESS, description, 
                userId, ipAddress, userAgent);
    }

    /**
     * Logs a failed authentication event
     */
    public void logFailedAuthentication(String identifier, String reason, String ipAddress, 
                                      String userAgent) {
        logEvent(EventType.LOGIN_FAILURE, EventCategory.AUTHENTICATION, EventStatus.FAILURE, 
                "Failed authentication for: " + identifier + " - " + reason, 
                null, ipAddress, userAgent);
    }

    /**
     * Logs a suspicious activity event
     */
    public void logSuspiciousActivity(String description, Long userId, String ipAddress, 
                                     String userAgent, String details) {
        logEvent(EventType.SUSPICIOUS_ACTIVITY, EventCategory.SECURITY, EventStatus.WARNING, 
                description, userId, ipAddress, userAgent);
    }

    /**
     * Logs a brute force attempt
     */
    public void logBruteForceAttempt(String identifier, String ipAddress, String userAgent) {
        logEvent(EventType.BRUTE_FORCE_ATTEMPT, EventCategory.SECURITY, EventStatus.WARNING, 
                "Brute force attempt detected for: " + identifier, 
                null, ipAddress, userAgent);
    }

    /**
     * Logs an unauthorized access attempt
     */
    public void logUnauthorizedAccess(String resource, String action, Long userId, 
                                     String ipAddress, String userAgent) {
        logEvent(EventType.UNAUTHORIZED_ACCESS, EventCategory.SECURITY, EventStatus.WARNING, 
                "Unauthorized access attempt to: " + resource + " - " + action, 
                userId, ipAddress, userAgent);
    }

    /**
     * Logs a system event
     */
    public void logSystemEvent(EventType eventType, String description, String details) {
        logEvent(eventType, EventCategory.SYSTEM, EventStatus.SUCCESS, description, 
                null, null, null);
    }

    /**
     * Logs an error event
     */
    public void logErrorEvent(EventType eventType, String description, String errorMessage, 
                             String stackTrace) {
        AuditLog auditLog = AuditLog.builder()
                .eventType(eventType)
                .category(EventCategory.SYSTEM)
                .status(EventStatus.ERROR)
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

    private AuditLog.SeverityLevel determineSeverity(EventType eventType, EventStatus status) {
        if (status == EventStatus.ERROR) {
            return AuditLog.SeverityLevel.HIGH;
        }
        
        if (status == EventStatus.FAILURE) {
            switch (eventType) {
                case LOGIN_FAILURE:
                case PASSWORD_RESET_FAILURE:
                case TOKEN_VALIDATION_FAILURE:
                    return AuditLog.SeverityLevel.MEDIUM;
                default:
                    return AuditLog.SeverityLevel.LOW;
            }
        }
        
        if (eventType == EventType.SUSPICIOUS_ACTIVITY || 
            eventType == EventType.BRUTE_FORCE_ATTEMPT || 
            eventType == EventType.UNAUTHORIZED_ACCESS) {
            return AuditLog.SeverityLevel.HIGH;
        }
        
        return AuditLog.SeverityLevel.LOW;
    }

    private Boolean determineRequiresAttention(EventType eventType, EventStatus status) {
        if (status == EventStatus.ERROR) {
            return true;
        }
        
        if (eventType == EventType.SUSPICIOUS_ACTIVITY || 
            eventType == EventType.BRUTE_FORCE_ATTEMPT || 
            eventType == EventType.UNAUTHORIZED_ACCESS ||
            eventType == EventType.ACCOUNT_COMPROMISED) {
            return true;
        }
        
        return false;
    }

    // ===========================================
    // Enumerations
    // ===========================================

    public enum EventType {
        // Authentication Events
        LOGIN_SUCCESS,
        LOGIN_FAILURE,
        LOGOUT,
        LOGIN_LOCKED,
        LOGIN_UNLOCKED,
        
        // Registration Events
        REGISTRATION_SUCCESS,
        REGISTRATION_FAILURE,
        EMAIL_VERIFICATION_SENT,
        EMAIL_VERIFICATION_SUCCESS,
        EMAIL_VERIFICATION_FAILURE,
        
        // Password Events
        PASSWORD_CHANGE_SUCCESS,
        PASSWORD_CHANGE_FAILURE,
        PASSWORD_RESET_REQUEST,
        PASSWORD_RESET_SUCCESS,
        PASSWORD_RESET_FAILURE,
        
        // Token Events
        TOKEN_GENERATED,
        TOKEN_REFRESHED,
        TOKEN_REVOKED,
        TOKEN_EXPIRED,
        TOKEN_VALIDATION_SUCCESS,
        TOKEN_VALIDATION_FAILURE,
        
        // PIN Events
        PIN_CREATED,
        PIN_UPDATED,
        PIN_DELETED,
        PIN_VALIDATION_SUCCESS,
        PIN_VALIDATION_FAILURE,
        PIN_LOCKED,
        PIN_UNLOCKED,
        
        // OAuth2 Events
        OAUTH2_LOGIN_SUCCESS,
        OAUTH2_LOGIN_FAILURE,
        OAUTH2_ACCOUNT_LINKED,
        OAUTH2_ACCOUNT_UNLINKED,
        
        // LDAP Events
        LDAP_LOGIN_SUCCESS,
        LDAP_LOGIN_FAILURE,
        LDAP_SYNC_SUCCESS,
        LDAP_SYNC_FAILURE,
        
        // Security Events
        SUSPICIOUS_ACTIVITY,
        BRUTE_FORCE_ATTEMPT,
        ACCOUNT_COMPROMISED,
        UNAUTHORIZED_ACCESS,
        
        // System Events
        SYSTEM_STARTUP,
        SYSTEM_SHUTDOWN,
        CONFIGURATION_CHANGE,
        DATABASE_ERROR,
        EXTERNAL_SERVICE_ERROR
    }

    public enum EventCategory {
        AUTHENTICATION,
        AUTHORIZATION,
        USER_MANAGEMENT,
        SECURITY,
        SYSTEM,
        AUDIT
    }

    public enum EventStatus {
        SUCCESS,
        FAILURE,
        ERROR,
        WARNING
    }
}
