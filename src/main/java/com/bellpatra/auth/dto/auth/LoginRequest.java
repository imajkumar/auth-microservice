package com.bellpatra.auth.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Login Request DTO
 * 
 * Supports multiple login methods:
 * - Username/Password
 * - Email/Password  
 * - Phone/Password
 * - Google OAuth2
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /**
     * Login identifier - can be username, email, or phone
     * The system will automatically detect the type
     */
    @NotBlank(message = "Login identifier is required")
    @Size(min = 3, max = 100, message = "Login identifier must be between 3 and 100 characters")
    private String identifier;

    /**
     * User password
     * Required for username/email/phone login
     * Not required for OAuth2 login
     */
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String password;

    /**
     * Remember me flag
     * If true, creates longer-lived refresh tokens
     */
    @Builder.Default
    private Boolean rememberMe = false;

    /**
     * Device identifier for tracking
     * Helps identify which device the user is logging in from
     */
    @Size(max = 100, message = "Device ID must not exceed 100 characters")
    private String deviceId;

    /**
     * Device name for user-friendly display
     */
    @Size(max = 100, message = "Device name must not exceed 100 characters")
    private String deviceName;

    /**
     * IP address of the client
     * Used for security tracking
     */
    @Size(max = 45, message = "IP address must not exceed 45 characters")
    private String ipAddress;

    /**
     * User agent string from the request
     * Used for device identification
     */
    @Size(max = 500, message = "User agent must not exceed 500 characters")
    private String userAgent;

    /**
     * Login method type
     * Helps determine the authentication flow
     */
    private LoginMethod loginMethod;

    /**
     * OAuth2 provider (if using OAuth2 login)
     */
    private OAuth2Provider oauth2Provider;

    /**
     * OAuth2 authorization code (if using OAuth2 login)
     */
    private String oauth2Code;

    /**
     * OAuth2 state parameter (if using OAuth2 login)
     */
    private String oauth2State;

    /**
     * CAPTCHA token for bot protection
     */
    private String captchaToken;

    /**
     * Login Method Enumeration
     */
    public enum LoginMethod {
        USERNAME_PASSWORD("Username/Password"),
        EMAIL_PASSWORD("Email/Password"),
        PHONE_PASSWORD("Phone/Password"),
        OAUTH2("OAuth2"),
        LDAP("LDAP");

        private final String displayName;

        LoginMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * OAuth2 Provider Enumeration
     */
    public enum OAuth2Provider {
        GOOGLE("Google"),
        FACEBOOK("Facebook"),
        GITHUB("GitHub"),
        MICROSOFT("Microsoft");

        private final String displayName;

        OAuth2Provider(String displayName) {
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
     * Determines the login method based on the identifier format
     */
    public LoginMethod determineLoginMethod() {
        if (identifier == null) {
            return null;
        }

        // Check if it's an email
        if (identifier.contains("@") && identifier.contains(".")) {
            return LoginMethod.EMAIL_PASSWORD;
        }

        // Check if it's a phone number
        if (identifier.matches("^\\+?[1-9]\\d{1,14}$")) {
            return LoginMethod.PHONE_PASSWORD;
        }

        // Default to username
        return LoginMethod.USERNAME_PASSWORD;
    }

    /**
     * Checks if this is an OAuth2 login request
     */
    public boolean isOAuth2Login() {
        return loginMethod == LoginMethod.OAUTH2 && oauth2Provider != null;
    }

    /**
     * Checks if this is a password-based login request
     */
    public boolean isPasswordLogin() {
        return loginMethod != LoginMethod.OAUTH2 && password != null && !password.trim().isEmpty();
    }

    /**
     * Checks if this is a remember me login
     */
    public boolean isRememberMe() {
        return Boolean.TRUE.equals(rememberMe);
    }

    /**
     * Validates the login request based on the login method
     */
    public boolean isValid() {
        if (isOAuth2Login()) {
            return oauth2Code != null && !oauth2Code.trim().isEmpty();
        } else {
            return isPasswordLogin() && identifier != null && !identifier.trim().isEmpty();
        }
    }
}
