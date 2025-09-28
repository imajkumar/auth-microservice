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
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * RefreshToken Entity - Manages JWT refresh tokens for extended authentication
 * 
 * Features:
 * - JWT refresh token management
 * - Token rotation for security
 * - Device tracking
 * - Session management
 * - Audit fields for tracking
 * - Automatic cleanup of expired tokens
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "refresh_tokens",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "token")
       },
       indexes = {
           @Index(name = "idx_refresh_token", columnList = "token"),
           @Index(name = "idx_refresh_user", columnList = "user_id"),
           @Index(name = "idx_refresh_device", columnList = "device_id"),
           @Index(name = "idx_refresh_expiry", columnList = "expires_at")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    /**
     * The refresh token string
     * Must be unique and cryptographically secure
     */
    @NotBlank(message = "Token is required")
    @Size(min = 32, max = 500, message = "Token must be between 32 and 500 characters")
    @Column(unique = true, nullable = false, length = 500)
    private String token;

    /**
     * User who owns this refresh token
     * Many-to-one relationship with User entity
     */
    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Device identifier for tracking
     * Helps identify which device the token belongs to
     */
    @Size(max = 100, message = "Device ID must not exceed 100 characters")
    @Column(length = 100)
    private String deviceId;

    /**
     * Device name for user-friendly display
     */
    @Size(max = 100, message = "Device name must not exceed 100 characters")
    @Column(length = 100)
    private String deviceName;

    /**
     * IP address where the token was created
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
     * Token expiry timestamp
     * Tokens are automatically cleaned up when expired
     */
    @NotNull(message = "Expiry time is required")
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    /**
     * Token creation timestamp
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Last time the token was used
     */
    private LocalDateTime lastUsedAt;

    /**
     * Whether the token is active
     * Can be revoked before expiry
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Token family for rotation
     * All tokens in the same family are invalidated when one is compromised
     */
    @Size(max = 100, message = "Token family must not exceed 100 characters")
    @Column(length = 100)
    private String tokenFamily;

    /**
     * Token version for rotation
     * Incremented when token is rotated
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer version = 1;

    /**
     * Whether this is a remember me token
     * Remember me tokens have longer expiry
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean rememberMe = false;

    /**
     * Token scope/permissions
     * JSON string containing allowed scopes
     */
    @Size(max = 1000, message = "Scope must not exceed 1000 characters")
    @Column(length = 1000)
    private String scope;

    /**
     * Number of failed attempts to use this token
     * Used for security monitoring
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer failedAttempts = 0;

    /**
     * Audit fields - Last update timestamp
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * User who created this record
     */
    @Column(updatable = false)
    private String createdBy;

    /**
     * User who last updated this record
     */
    private String updatedBy;

    /**
     * Soft delete flag
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean deleted = false;

    /**
     * Soft delete timestamp
     */
    private LocalDateTime deletedAt;

    /**
     * User who deleted this record
     */
    private String deletedBy;

    // ===========================================
    // Business Logic Methods
    // ===========================================

    /**
     * Checks if the token is expired
     */
    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }

    /**
     * Checks if the token is valid (not expired and active)
     */
    public boolean isValid() {
        return active && !isExpired() && !deleted;
    }

    /**
     * Revokes the token
     */
    public void revoke() {
        this.active = false;
    }

    /**
     * Revokes the token with reason
     */
    public void revoke(String reason) {
        this.active = false;
        // Could add a reason field if needed
    }

    /**
     * Updates the last used timestamp
     */
    public void updateLastUsed() {
        this.lastUsedAt = LocalDateTime.now();
    }

    /**
     * Rotates the token
     * Creates a new token family and increments version
     */
    public void rotate() {
        this.version++;
        this.lastUsedAt = LocalDateTime.now();
    }

    /**
     * Extends the token expiry
     * Useful for remember me functionality
     */
    public void extendExpiry(int days) {
        this.expiresAt = LocalDateTime.now().plusDays(days);
    }

    /**
     * Gets the time until expiry in minutes
     */
    public long getMinutesUntilExpiry() {
        if (isExpired()) {
            return 0;
        }
        return java.time.Duration.between(LocalDateTime.now(), expiresAt).toMinutes();
    }

    /**
     * Gets the time since last used in minutes
     */
    public long getMinutesSinceLastUsed() {
        if (lastUsedAt == null) {
            return java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes();
        }
        return java.time.Duration.between(lastUsedAt, LocalDateTime.now()).toMinutes();
    }

    /**
     * Checks if the token is from the same device
     */
    public boolean isFromSameDevice(String deviceId) {
        return this.deviceId != null && this.deviceId.equals(deviceId);
    }

    /**
     * Checks if the token is from the same IP
     */
    public boolean isFromSameIP(String ipAddress) {
        return this.ipAddress != null && this.ipAddress.equals(ipAddress);
    }

    /**
     * Soft delete the token
     */
    public void softDelete(String deletedBy) {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = deletedBy;
        this.active = false;
    }

    /**
     * Restore soft deleted token
     */
    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
        this.active = true;
    }

    /**
     * Creates a new token family
     */
    public static String generateTokenFamily() {
        return java.util.UUID.randomUUID().toString();
    }

    /**
     * Token Status Enumeration
     */
    public enum TokenStatus {
        ACTIVE("Active"),
        EXPIRED("Expired"),
        REVOKED("Revoked"),
        DELETED("Deleted");

        private final String displayName;

        TokenStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Gets the current token status
     */
    public TokenStatus getStatus() {
        if (deleted) {
            return TokenStatus.DELETED;
        }
        if (!active) {
            return TokenStatus.REVOKED;
        }
        if (isExpired()) {
            return TokenStatus.EXPIRED;
        }
        return TokenStatus.ACTIVE;
    }
}
