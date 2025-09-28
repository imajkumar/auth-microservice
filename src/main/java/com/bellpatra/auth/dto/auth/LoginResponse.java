package com.bellpatra.auth.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Login Response DTO
 * 
 * Contains authentication tokens and user information
 * after successful login
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /**
     * JWT Access Token
     * Used for API authentication
     */
    private String accessToken;

    /**
     * JWT Refresh Token
     * Used to obtain new access tokens
     */
    private String refreshToken;

    /**
     * Token type (usually "Bearer")
     */
    @Builder.Default
    private String tokenType = "Bearer";

    /**
     * Access token expiry time in seconds
     */
    private Long expiresIn;

    /**
     * Refresh token expiry time in seconds
     */
    private Long refreshExpiresIn;

    /**
     * User information
     */
    private UserInfo user;

    /**
     * User roles
     */
    private List<String> roles;

    /**
     * User permissions
     */
    private List<String> permissions;

    /**
     * Session information
     */
    private SessionInfo session;

    /**
     * Security information
     */
    private SecurityInfo security;

    /**
     * User Info DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        /**
         * User ID
         */
        private UUID id;

        /**
         * Username
         */
        private String username;

        /**
         * Email address
         */
        private String email;

        /**
         * Phone number
         */
        private String phone;

        /**
         * First name
         */
        private String firstName;

        /**
         * Last name
         */
        private String lastName;

        /**
         * Full name
         */
        private String fullName;

        /**
         * Profile picture URL
         */
        private String profilePictureUrl;

        /**
         * User status
         */
        private String status;

        /**
         * Email verification status
         */
        private Boolean emailVerified;

        /**
         * Last login timestamp
         */
        private LocalDateTime lastLoginAt;

        /**
         * User preferences
         */
        private UserPreferences preferences;
    }

    /**
     * User Preferences DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserPreferences {
        /**
         * Preferred language
         */
        private String language;

        /**
         * Timezone
         */
        private String timezone;

        /**
         * Theme preference
         */
        private String theme;

        /**
         * Notification preferences
         */
        private NotificationPreferences notifications;
    }

    /**
     * Notification Preferences DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotificationPreferences {
        /**
         * Email notifications enabled
         */
        private Boolean emailEnabled;

        /**
         * SMS notifications enabled
         */
        private Boolean smsEnabled;

        /**
         * Push notifications enabled
         */
        private Boolean pushEnabled;

        /**
         * Security notifications enabled
         */
        private Boolean securityEnabled;
    }

    /**
     * Session Info DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SessionInfo {
        /**
         * Session ID
         */
        private UUID sessionId;

        /**
         * Device ID
         */
        private String deviceId;

        /**
         * Device name
         */
        private String deviceName;

        /**
         * IP address
         */
        private String ipAddress;

        /**
         * User agent
         */
        private String userAgent;

        /**
         * Session creation time
         */
        private LocalDateTime createdAt;

        /**
         * Session expiry time
         */
        private LocalDateTime expiresAt;

        /**
         * Whether this is a remember me session
         */
        private Boolean rememberMe;

        /**
         * Session timeout in minutes
         */
        private Integer timeoutMinutes;
    }

    /**
     * Security Info DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SecurityInfo {
        /**
         * Two-factor authentication enabled
         */
        private Boolean twoFactorEnabled;

        /**
         * PIN authentication enabled
         */
        private Boolean pinEnabled;

        /**
         * OAuth2 providers linked
         */
        private List<String> linkedProviders;

        /**
         * Last password change
         */
        private LocalDateTime lastPasswordChange;

        /**
         * Security score
         */
        private Integer securityScore;

        /**
         * Security recommendations
         */
        private List<String> securityRecommendations;

        /**
         * Failed login attempts
         */
        private Integer failedLoginAttempts;

        /**
         * Account locked until
         */
        private LocalDateTime lockedUntil;
    }

    // ===========================================
    // Business Logic Methods
    // ===========================================

    /**
     * Checks if the user has a specific role
     */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    /**
     * Checks if the user has any of the specified roles
     */
    public boolean hasAnyRole(String... roles) {
        if (this.roles == null) {
            return false;
        }
        for (String role : roles) {
            if (this.roles.contains(role)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the user has a specific permission
     */
    public boolean hasPermission(String permission) {
        return permissions != null && permissions.contains(permission);
    }

    /**
     * Checks if the user has any of the specified permissions
     */
    public boolean hasAnyPermission(String... permissions) {
        if (this.permissions == null) {
            return false;
        }
        for (String permission : permissions) {
            if (this.permissions.contains(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the session is a remember me session
     */
    public boolean isRememberMeSession() {
        return session != null && Boolean.TRUE.equals(session.getRememberMe());
    }

    /**
     * Checks if the user account is locked
     */
    public boolean isAccountLocked() {
        return security != null && 
               security.getLockedUntil() != null && 
               security.getLockedUntil().isAfter(LocalDateTime.now());
    }

    /**
     * Gets the session timeout in minutes
     */
    public Integer getSessionTimeoutMinutes() {
        return session != null ? session.getTimeoutMinutes() : null;
    }

    /**
     * Checks if the user needs to change password
     */
    public boolean needsPasswordChange() {
        if (security == null || security.getLastPasswordChange() == null) {
            return false;
        }
        // Password should be changed every 90 days
        return security.getLastPasswordChange().isBefore(LocalDateTime.now().minusDays(90));
    }
}
