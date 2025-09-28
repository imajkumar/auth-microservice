package com.bellpatra.auth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
 * Pin Entity - Manages 4-digit PIN for system lock/unlock functionality
 * 
 * Features:
 * - 4-digit PIN authentication
 * - PIN encryption and hashing
 * - Failed attempt tracking
 * - PIN expiry and rotation
 * - Device-specific PINs
 * - Audit fields for tracking
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "pins",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"user_id", "device_id"})
       },
       indexes = {
           @Index(name = "idx_pin_user", columnList = "user_id"),
           @Index(name = "idx_pin_device", columnList = "device_id"),
           @Index(name = "idx_pin_active", columnList = "active")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pin {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    /**
     * User who owns this PIN
     * Many-to-one relationship with User entity
     */
    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Hashed PIN value
     * Never store plain text PIN
     */
    @NotBlank(message = "Hashed PIN is required")
    @Size(max = 255, message = "Hashed PIN must not exceed 255 characters")
    @Column(nullable = false, length = 255)
    private String hashedPin;

    /**
     * Device identifier for device-specific PINs
     * Allows different PINs for different devices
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
     * PIN creation timestamp
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * PIN expiry timestamp
     * PINs should be rotated periodically for security
     */
    private LocalDateTime expiresAt;

    /**
     * Last time the PIN was used successfully
     */
    private LocalDateTime lastUsedAt;

    /**
     * Whether the PIN is active
     * Can be deactivated without deletion
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Failed attempt counter
     * Locks PIN after maximum attempts
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer failedAttempts = 0;

    /**
     * Maximum allowed failed attempts
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer maxFailedAttempts = 5;

    /**
     * PIN locked until timestamp
     * Set when max failed attempts reached
     */
    private LocalDateTime lockedUntil;

    /**
     * PIN version for rotation
     * Incremented when PIN is changed
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer version = 1;

    /**
     * Whether this is a temporary PIN
     * Temporary PINs have shorter expiry
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean temporary = false;

    /**
     * PIN purpose/type
     * Examples: SYSTEM_LOCK, QUICK_ACCESS, EMERGENCY
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PinPurpose purpose = PinPurpose.SYSTEM_LOCK;

    /**
     * IP address where PIN was created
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
     * Checks if the PIN is expired
     */
    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }

    /**
     * Checks if the PIN is locked
     */
    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    /**
     * Checks if the PIN is valid (not expired, not locked, and active)
     */
    public boolean isValid() {
        return active && !isExpired() && !isLocked() && !deleted;
    }

    /**
     * Validates the provided PIN
     * This method should be implemented with proper hashing comparison
     */
    public boolean validatePin(String providedPin) {
        if (!isValid()) {
            return false;
        }
        
        // This should use proper password hashing (BCrypt, Argon2, etc.)
        // For now, this is a placeholder
        boolean isValid = hashedPin.equals(hashPin(providedPin));
        
        if (isValid) {
            updateLastUsed();
            resetFailedAttempts();
        } else {
            incrementFailedAttempts();
        }
        
        return isValid;
    }

    /**
     * Updates the PIN
     * Increments version and updates hash
     */
    public void updatePin(String newPin) {
        this.hashedPin = hashPin(newPin);
        this.version++;
        this.failedAttempts = 0;
        this.lockedUntil = null;
        this.lastUsedAt = LocalDateTime.now();
    }

    /**
     * Increments failed attempt counter
     * Locks PIN if max attempts reached
     */
    public void incrementFailedAttempts() {
        this.failedAttempts++;
        if (this.failedAttempts >= this.maxFailedAttempts) {
            lockPin();
        }
    }

    /**
     * Resets failed attempt counter
     */
    public void resetFailedAttempts() {
        this.failedAttempts = 0;
        this.lockedUntil = null;
    }

    /**
     * Locks the PIN
     */
    public void lockPin() {
        this.lockedUntil = LocalDateTime.now().plusMinutes(30); // Lock for 30 minutes
    }

    /**
     * Unlocks the PIN
     */
    public void unlockPin() {
        this.lockedUntil = null;
        this.failedAttempts = 0;
    }

    /**
     * Updates last used timestamp
     */
    public void updateLastUsed() {
        this.lastUsedAt = LocalDateTime.now();
    }

    /**
     * Deactivates the PIN
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * Activates the PIN
     */
    public void activate() {
        this.active = true;
        this.failedAttempts = 0;
        this.lockedUntil = null;
    }

    /**
     * Sets PIN expiry
     */
    public void setExpiry(int days) {
        this.expiresAt = LocalDateTime.now().plusDays(days);
    }

    /**
     * Gets the time until expiry in minutes
     */
    public long getMinutesUntilExpiry() {
        if (expiresAt == null) {
            return Long.MAX_VALUE; // Never expires
        }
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
     * Soft delete the PIN
     */
    public void softDelete(String deletedBy) {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = deletedBy;
        this.active = false;
    }

    /**
     * Restore soft deleted PIN
     */
    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
        this.active = true;
    }

    /**
     * Hashes the PIN using secure hashing algorithm
     * This is a placeholder - implement with proper hashing
     */
    private String hashPin(String pin) {
        // TODO: Implement proper password hashing (BCrypt, Argon2, etc.)
        // For now, using simple hash for demonstration
        return String.valueOf(pin.hashCode());
    }

    /**
     * PIN Purpose Enumeration
     */
    public enum PinPurpose {
        SYSTEM_LOCK("System Lock"),
        QUICK_ACCESS("Quick Access"),
        EMERGENCY("Emergency Access"),
        ADMIN_OVERRIDE("Admin Override");

        private final String displayName;

        PinPurpose(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * PIN Status Enumeration
     */
    public enum PinStatus {
        ACTIVE("Active"),
        EXPIRED("Expired"),
        LOCKED("Locked"),
        INACTIVE("Inactive"),
        DELETED("Deleted");

        private final String displayName;

        PinStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Gets the current PIN status
     */
    public PinStatus getStatus() {
        if (deleted) {
            return PinStatus.DELETED;
        }
        if (!active) {
            return PinStatus.INACTIVE;
        }
        if (isLocked()) {
            return PinStatus.LOCKED;
        }
        if (isExpired()) {
            return PinStatus.EXPIRED;
        }
        return PinStatus.ACTIVE;
    }

    /**
     * Validates PIN format (4 digits)
     */
    public static boolean isValidPinFormat(String pin) {
        return pin != null && 
               pin.matches("^\\d{4}$") && 
               !pin.matches("(\\d)\\1{3}") && // Not all same digits
               !pin.matches("0123|1234|2345|3456|4567|5678|6789|7890|8901|9012") && // Not sequential
               !pin.matches("9876|8765|7654|6543|5432|4321|3210|2109|1098|0987"); // Not reverse sequential
    }
}
