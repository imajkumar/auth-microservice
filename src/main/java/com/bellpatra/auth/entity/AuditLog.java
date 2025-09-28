package com.bellpatra.auth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * AuditLog Entity - Tracks all authentication and authorization events
 * 
 * Features:
 * - Comprehensive audit trail
 * - Security event tracking
 * - Compliance logging
 * - Performance monitoring
 * - Debugging support
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "audit_logs",
       indexes = {
           @Index(name = "idx_audit_user", columnList = "user_id"),
           @Index(name = "idx_audit_event", columnList = "event_type"),
           @Index(name = "idx_audit_timestamp", columnList = "timestamp"),
           @Index(name = "idx_audit_ip", columnList = "ip_address"),
           @Index(name = "idx_audit_status", columnList = "status")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    /**
     * User who performed the action (if applicable)
     * Can be null for system events
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * Type of event that occurred
     */
    @NotNull(message = "Event type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private EventType eventType;

    /**
     * Event category for grouping
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EventCategory category;

    /**
     * Event status (SUCCESS, FAILURE, ERROR)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status;

    /**
     * Event description
     */
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(nullable = false, length = 500)
    private String description;

    /**
     * Additional details about the event
     * JSON format for structured data
     */
    @Size(max = 2000, message = "Details must not exceed 2000 characters")
    @Column(length = 2000)
    private String details;

    /**
     * IP address where the event originated
     */
    @Size(max = 45, message = "IP address must not exceed 45 characters")
    @Column(length = 45)
    private String ipAddress;

    /**
     * User agent string from the request
     */
    @Size(max = 500, message = "User agent must not exceed 500 characters")
    @Column(length = 500)
    private String userAgent;

    /**
     * Device identifier
     */
    @Size(max = 100, message = "Device ID must not exceed 100 characters")
    @Column(length = 100)
    private String deviceId;

    /**
     * Session ID associated with the event
     */
    @Size(max = 100, message = "Session ID must not exceed 100 characters")
    @Column(length = 100)
    private String sessionId;

    /**
     * Request ID for tracing
     */
    @Size(max = 100, message = "Request ID must not exceed 100 characters")
    @Column(length = 100)
    private String requestId;

    /**
     * Event timestamp
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    /**
     * Event duration in milliseconds
     * For performance tracking
     */
    private Long durationMs;

    /**
     * Error message if event failed
     */
    @Size(max = 1000, message = "Error message must not exceed 1000 characters")
    @Column(length = 1000)
    private String errorMessage;

    /**
     * Error code if event failed
     */
    @Size(max = 50, message = "Error code must not exceed 50 characters")
    @Column(length = 50)
    private String errorCode;

    /**
     * Stack trace if event failed
     */
    @Column(columnDefinition = "TEXT")
    private String stackTrace;

    /**
     * Resource that was accessed
     */
    @Size(max = 200, message = "Resource must not exceed 200 characters")
    @Column(length = 200)
    private String resource;

    /**
     * Action that was performed
     */
    @Size(max = 100, message = "Action must not exceed 100 characters")
    @Column(length = 100)
    private String action;

    /**
     * Result of the action
     */
    @Size(max = 200, message = "Result must not exceed 200 characters")
    @Column(length = 200)
    private String result;

    /**
     * Severity level of the event
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SeverityLevel severity = SeverityLevel.INFO;

    /**
     * Whether the event requires immediate attention
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean requiresAttention = false;

    /**
     * Whether the event has been reviewed
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean reviewed = false;

    /**
     * Review notes
     */
    @Size(max = 1000, message = "Review notes must not exceed 1000 characters")
    @Column(length = 1000)
    private String reviewNotes;

    /**
     * User who reviewed the event
     */
    @Size(max = 100, message = "Reviewed by must not exceed 100 characters")
    @Column(length = 100)
    private String reviewedBy;

    /**
     * Review timestamp
     */
    private LocalDateTime reviewedAt;

    // ===========================================
    // Enumerations
    // ===========================================

    /**
     * Event Type Enumeration
     */
    public enum EventType {
        // Authentication Events
        LOGIN_SUCCESS("Login Success"),
        LOGIN_FAILURE("Login Failure"),
        LOGOUT("Logout"),
        LOGIN_LOCKED("Login Locked"),
        LOGIN_UNLOCKED("Login Unlocked"),
        
        // Registration Events
        REGISTRATION_SUCCESS("Registration Success"),
        REGISTRATION_FAILURE("Registration Failure"),
        EMAIL_VERIFICATION_SENT("Email Verification Sent"),
        EMAIL_VERIFICATION_SUCCESS("Email Verification Success"),
        EMAIL_VERIFICATION_FAILURE("Email Verification Failure"),
        
        // Password Events
        PASSWORD_CHANGE_SUCCESS("Password Change Success"),
        PASSWORD_CHANGE_FAILURE("Password Change Failure"),
        PASSWORD_RESET_REQUEST("Password Reset Request"),
        PASSWORD_RESET_SUCCESS("Password Reset Success"),
        PASSWORD_RESET_FAILURE("Password Reset Failure"),
        
        // Token Events
        TOKEN_GENERATED("Token Generated"),
        TOKEN_REFRESHED("Token Refreshed"),
        TOKEN_REVOKED("Token Revoked"),
        TOKEN_EXPIRED("Token Expired"),
        TOKEN_VALIDATION_SUCCESS("Token Validation Success"),
        TOKEN_VALIDATION_FAILURE("Token Validation Failure"),
        
        // PIN Events
        PIN_CREATED("PIN Created"),
        PIN_UPDATED("PIN Updated"),
        PIN_DELETED("PIN Deleted"),
        PIN_VALIDATION_SUCCESS("PIN Validation Success"),
        PIN_VALIDATION_FAILURE("PIN Validation Failure"),
        PIN_LOCKED("PIN Locked"),
        PIN_UNLOCKED("PIN Unlocked"),
        
        // OAuth2 Events
        OAUTH2_LOGIN_SUCCESS("OAuth2 Login Success"),
        OAUTH2_LOGIN_FAILURE("OAuth2 Login Failure"),
        OAUTH2_ACCOUNT_LINKED("OAuth2 Account Linked"),
        OAUTH2_ACCOUNT_UNLINKED("OAuth2 Account Unlinked"),
        
        // LDAP Events
        LDAP_LOGIN_SUCCESS("LDAP Login Success"),
        LDAP_LOGIN_FAILURE("LDAP Login Failure"),
        LDAP_SYNC_SUCCESS("LDAP Sync Success"),
        LDAP_SYNC_FAILURE("LDAP Sync Failure"),
        
        // Security Events
        SUSPICIOUS_ACTIVITY("Suspicious Activity"),
        BRUTE_FORCE_ATTEMPT("Brute Force Attempt"),
        ACCOUNT_COMPROMISED("Account Compromised"),
        UNAUTHORIZED_ACCESS("Unauthorized Access"),
        
        // System Events
        SYSTEM_STARTUP("System Startup"),
        SYSTEM_SHUTDOWN("System Shutdown"),
        CONFIGURATION_CHANGE("Configuration Change"),
        DATABASE_ERROR("Database Error"),
        EXTERNAL_SERVICE_ERROR("External Service Error");

        private final String displayName;

        EventType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Event Category Enumeration
     */
    public enum EventCategory {
        AUTHENTICATION("Authentication"),
        AUTHORIZATION("Authorization"),
        USER_MANAGEMENT("User Management"),
        SECURITY("Security"),
        SYSTEM("System"),
        AUDIT("Audit");

        private final String displayName;

        EventCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Event Status Enumeration
     */
    public enum EventStatus {
        SUCCESS("Success"),
        FAILURE("Failure"),
        ERROR("Error"),
        WARNING("Warning");

        private final String displayName;

        EventStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Severity Level Enumeration
     */
    public enum SeverityLevel {
        LOW("Low"),
        MEDIUM("Medium"),
        HIGH("High"),
        CRITICAL("Critical"),
        INFO("Info");

        private final String displayName;

        SeverityLevel(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ===========================================
    // Business Logic Methods
    // ===========================================

    /**
     * Marks the event as reviewed
     */
    public void markAsReviewed(String reviewedBy, String reviewNotes) {
        this.reviewed = true;
        this.reviewedBy = reviewedBy;
        this.reviewedAt = LocalDateTime.now();
        this.reviewNotes = reviewNotes;
    }

    /**
     * Marks the event as requiring attention
     */
    public void markAsRequiringAttention() {
        this.requiresAttention = true;
        this.severity = SeverityLevel.HIGH;
    }

    /**
     * Checks if the event is a security event
     */
    public boolean isSecurityEvent() {
        return category == EventCategory.SECURITY || 
               eventType.name().contains("FAILURE") ||
               eventType.name().contains("SUSPICIOUS") ||
               eventType.name().contains("UNAUTHORIZED");
    }

    /**
     * Checks if the event is an error
     */
    public boolean isError() {
        return status == EventStatus.ERROR || 
               status == EventStatus.FAILURE ||
               errorMessage != null;
    }

    /**
     * Gets the event age in minutes
     */
    public long getAgeInMinutes() {
        return java.time.Duration.between(timestamp, LocalDateTime.now()).toMinutes();
    }

    /**
     * Gets the event age in hours
     */
    public long getAgeInHours() {
        return java.time.Duration.between(timestamp, LocalDateTime.now()).toHours();
    }

    /**
     * Checks if the event is recent (within last hour)
     */
    public boolean isRecent() {
        return getAgeInMinutes() < 60;
    }

    /**
     * Checks if the event is old (older than 24 hours)
     */
    public boolean isOld() {
        return getAgeInHours() > 24;
    }
}
