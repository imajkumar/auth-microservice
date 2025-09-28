package com.bellpatra.auth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * User Entity - Represents a user in the authentication system
 * Implements UserDetails for Spring Security integration
 * 
 * Features:
 * - Multiple login methods (email, username, phone)
 * - Role-based access control
 * - Account status management
 * - Audit fields for tracking
 * - Password reset capabilities
 * - Remember me functionality
 * - Google OAuth2 integration support
 * - LDAP integration support (future)
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "users", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "email"),
           @UniqueConstraint(columnNames = "username"),
           @UniqueConstraint(columnNames = "phone")
       },
       indexes = {
           @Index(name = "idx_user_email", columnList = "email"),
           @Index(name = "idx_user_username", columnList = "username"),
           @Index(name = "idx_user_phone", columnList = "phone"),
           @Index(name = "idx_user_status", columnList = "status")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    /**
     * Unique username for login
     * Must be 3-20 characters, alphanumeric and underscores only
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    @Column(unique = true, nullable = false, length = 20)
    private String username;

    /**
     * User's email address - primary login method
     * Must be a valid email format
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    /**
     * User's phone number - alternative login method
     * Must be 10-15 digits
     */
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid")
    @Column(unique = true, length = 15)
    private String phone;

    /**
     * Encrypted password using BCrypt
     * Minimum 8 characters, must contain uppercase, lowercase, number, and special character
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
             message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character")
    @Column(nullable = false)
    private String password;

    /**
     * User's first name
     */
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String firstName;

    /**
     * User's last name
     */
    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String lastName;

    /**
     * User's account status
     * ACTIVE - User can login
     * INACTIVE - User account is disabled
     * LOCKED - User account is locked due to failed attempts
     * PENDING - User account pending email verification
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.PENDING;

    /**
     * User's roles for authorization
     * Many-to-many relationship with Role entity
     */
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;

    /**
     * Email verification status
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;

    /**
     * Email verification token
     */
    @Column(length = 100)
    private String emailVerificationToken;

    /**
     * Email verification token expiry
     */
    private LocalDateTime emailVerificationExpiry;

    /**
     * Password reset token
     */
    @Column(length = 100)
    private String passwordResetToken;

    /**
     * Password reset token expiry
     */
    private LocalDateTime passwordResetExpiry;

    /**
     * Remember me functionality
     * If true, user will be remembered for extended period
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean rememberMe = false;

    /**
     * Google OAuth2 integration
     * Google user ID for OAuth2 login
     */
    @Column(length = 50)
    private String googleId;

    /**
     * LDAP integration (future)
     * LDAP distinguished name
     */
    @Column(length = 255)
    private String ldapDn;

    /**
     * Last login timestamp
     */
    private LocalDateTime lastLoginAt;

    /**
     * Failed login attempts counter
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    /**
     * Account locked until timestamp
     */
    private LocalDateTime lockedUntil;

    /**
     * User's profile picture URL
     */
    @Column(length = 500)
    private String profilePictureUrl;

    /**
     * User's preferred language
     */
    @Column(length = 10)
    @Builder.Default
    private String preferredLanguage = "en";

    /**
     * User's timezone
     */
    @Column(length = 50)
    @Builder.Default
    private String timezone = "UTC";

    /**
     * Audit fields - Creation timestamp
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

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
    // Spring Security UserDetails Implementation
    // ===========================================

    /**
     * Returns the authorities granted to the user
     * Converts roles to Spring Security authorities
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .toList();
    }

    /**
     * Returns the password used to authenticate the user
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Returns the username used to authenticate the user
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * Indicates whether the user's account has expired
     */
    @Override
    public boolean isAccountNonExpired() {
        return true; // Account never expires
    }

    /**
     * Indicates whether the user is locked or unlocked
     */
    @Override
    public boolean isAccountNonLocked() {
        return status != UserStatus.LOCKED && 
               (lockedUntil == null || lockedUntil.isBefore(LocalDateTime.now()));
    }

    /**
     * Indicates whether the user's credentials (password) have expired
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Credentials never expire
    }

    /**
     * Indicates whether the user is enabled or disabled
     */
    @Override
    public boolean isEnabled() {
        return status == UserStatus.ACTIVE && !deleted;
    }

    // ===========================================
    // Business Logic Methods
    // ===========================================

    /**
     * Checks if the user account is locked
     */
    public boolean isAccountLocked() {
        return status == UserStatus.LOCKED || 
               (lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now()));
    }

    /**
     * Locks the user account
     */
    public void lockAccount() {
        this.status = UserStatus.LOCKED;
        this.lockedUntil = LocalDateTime.now().plusMinutes(30); // Lock for 30 minutes
    }

    /**
     * Unlocks the user account
     */
    public void unlockAccount() {
        this.status = UserStatus.ACTIVE;
        this.lockedUntil = null;
        this.failedLoginAttempts = 0;
    }

    /**
     * Increments failed login attempts
     */
    public void incrementFailedLoginAttempts() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            lockAccount();
        }
    }

    /**
     * Resets failed login attempts
     */
    public void resetFailedLoginAttempts() {
        this.failedLoginAttempts = 0;
    }

    /**
     * Updates last login timestamp
     */
    public void updateLastLogin() {
        this.lastLoginAt = LocalDateTime.now();
        resetFailedLoginAttempts();
    }

    /**
     * Gets user's full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Checks if user has a specific role
     */
    public boolean hasRole(String roleName) {
        return roles.stream()
                .anyMatch(role -> role.getName().equals(roleName));
    }

    /**
     * Soft delete the user
     */
    public void softDelete(String deletedBy) {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = deletedBy;
        this.status = UserStatus.INACTIVE;
    }

    /**
     * Restore soft deleted user
     */
    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
        this.status = UserStatus.ACTIVE;
    }

    /**
     * User Status Enumeration
     */
    public enum UserStatus {
        ACTIVE("Active"),
        INACTIVE("Inactive"),
        LOCKED("Locked"),
        PENDING("Pending Verification");

        private final String displayName;

        UserStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
