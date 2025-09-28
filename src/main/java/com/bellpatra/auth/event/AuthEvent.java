package com.bellpatra.auth.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Authentication Event DTO for Kafka messaging
 * 
 * This class represents authentication-related events that are published to Kafka
 * for security monitoring, audit trails, and other microservices to consume.
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthEvent {
    
    /**
     * Unique event ID
     */
    private String eventId;
    
    /**
     * Event type
     */
    private EventType eventType;
    
    /**
     * User ID associated with the event
     */
    private UUID userId;
    
    /**
     * Username
     */
    private String username;
    
    /**
     * Email address
     */
    private String email;
    
    /**
     * IP address of the request
     */
    private String ipAddress;
    
    /**
     * User agent string
     */
    private String userAgent;
    
    /**
     * Device information
     */
    private String deviceInfo;
    
    /**
     * Session ID
     */
    private String sessionId;
    
    /**
     * Event timestamp
     */
    private LocalDateTime timestamp;
    
    /**
     * Success or failure status
     */
    private boolean success;
    
    /**
     * Failure reason if applicable
     */
    private String failureReason;
    
    /**
     * Additional event data as JSON string
     */
    private String eventData;
    
    /**
     * Source service that generated the event
     */
    private String sourceService;
    
    /**
     * Event version for schema evolution
     */
    private String eventVersion;
    
    /**
     * Correlation ID for tracing
     */
    private String correlationId;
    
    /**
     * Authentication Event Types
     */
    public enum EventType {
        LOGIN_SUCCESS("auth.login.success"),
        LOGIN_FAILED("auth.login.failed"),
        LOGOUT("auth.logout"),
        TOKEN_REFRESH("auth.token.refresh"),
        TOKEN_REVOKED("auth.token.revoked"),
        PASSWORD_RESET_REQUEST("auth.password.reset.request"),
        PASSWORD_RESET_SUCCESS("auth.password.reset.success"),
        PASSWORD_RESET_FAILED("auth.password.reset.failed"),
        ACCOUNT_LOCKED("auth.account.locked"),
        ACCOUNT_UNLOCKED("auth.account.unlocked"),
        MFA_ENABLED("auth.mfa.enabled"),
        MFA_DISABLED("auth.mfa.disabled"),
        MFA_VERIFIED("auth.mfa.verified"),
        MFA_FAILED("auth.mfa.failed"),
        SUSPICIOUS_ACTIVITY("auth.suspicious.activity"),
        BRUTE_FORCE_ATTEMPT("auth.brute.force.attempt"),
        SESSION_EXPIRED("auth.session.expired"),
        SESSION_CREATED("auth.session.created"),
        SESSION_DESTROYED("auth.session.destroyed");
        
        private final String eventName;
        
        EventType(String eventName) {
            this.eventName = eventName;
        }
        
        public String getEventName() {
            return eventName;
        }
    }
    
    /**
     * Creates a new AuthEvent with default values
     */
    public static AuthEvent create(EventType eventType, UUID userId, String username, String email, boolean success) {
        return AuthEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .userId(userId)
                .username(username)
                .email(email)
                .success(success)
                .timestamp(LocalDateTime.now())
                .sourceService("auth-service")
                .eventVersion("1.0")
                .build();
    }
}
