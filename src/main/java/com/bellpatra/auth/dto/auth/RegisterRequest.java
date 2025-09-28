package com.bellpatra.auth.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User Registration Request DTO
 * 
 * Handles user registration with validation
 * Supports multiple registration methods
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    /**
     * Username - must be unique
     * 3-20 characters, alphanumeric and underscores only
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    private String username;

    /**
     * Email address - must be unique
     * Must be a valid email format
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    /**
     * Phone number - optional, must be unique if provided
     * Must be 10-15 digits
     */
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid")
    @Size(max = 15, message = "Phone number must not exceed 15 characters")
    private String phone;

    /**
     * Password - must meet security requirements
     * Minimum 8 characters, must contain uppercase, lowercase, number, and special character
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
             message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character")
    private String password;

    /**
     * Password confirmation - must match password
     */
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;

    /**
     * First name
     */
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must not exceed 50 characters")
    private String firstName;

    /**
     * Last name
     */
    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must not exceed 50 characters")
    private String lastName;

    /**
     * Registration method
     */
    @Builder.Default
    private RegistrationMethod registrationMethod = RegistrationMethod.EMAIL;

    /**
     * OAuth2 provider (if using OAuth2 registration)
     */
    private OAuth2Provider oauth2Provider;

    /**
     * OAuth2 authorization code (if using OAuth2 registration)
     */
    private String oauth2Code;

    /**
     * OAuth2 state parameter (if using OAuth2 registration)
     */
    private String oauth2State;

    /**
     * Remember me flag
     * If true, creates longer-lived refresh tokens
     */
    @Builder.Default
    private Boolean rememberMe = false;

    /**
     * Terms and conditions acceptance
     */
    @Builder.Default
    private Boolean acceptTerms = false;

    /**
     * Privacy policy acceptance
     */
    @Builder.Default
    private Boolean acceptPrivacyPolicy = false;

    /**
     * Marketing communications consent
     */
    @Builder.Default
    private Boolean marketingConsent = false;

    /**
     * CAPTCHA token for bot protection
     */
    private String captchaToken;

    /**
     * Referral code (if any)
     */
    @Size(max = 50, message = "Referral code must not exceed 50 characters")
    private String referralCode;

    /**
     * Preferred language
     */
    @Builder.Default
    private String preferredLanguage = "en";

    /**
     * Timezone
     */
    @Builder.Default
    private String timezone = "UTC";

    /**
     * Device information
     */
    private DeviceInfo device;

    /**
     * Registration Method Enumeration
     */
    public enum RegistrationMethod {
        EMAIL("Email"),
        PHONE("Phone"),
        OAUTH2("OAuth2"),
        LDAP("LDAP");

        private final String displayName;

        RegistrationMethod(String displayName) {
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

    /**
     * Device Information DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceInfo {
        /**
         * Device ID
         */
        @Size(max = 100, message = "Device ID must not exceed 100 characters")
        private String deviceId;

        /**
         * Device name
         */
        @Size(max = 100, message = "Device name must not exceed 100 characters")
        private String deviceName;

        /**
         * Device type
         */
        private DeviceType deviceType;

        /**
         * Operating system
         */
        @Size(max = 50, message = "Operating system must not exceed 50 characters")
        private String operatingSystem;

        /**
         * Browser
         */
        @Size(max = 50, message = "Browser must not exceed 50 characters")
        private String browser;

        /**
         * IP address
         */
        @Size(max = 45, message = "IP address must not exceed 45 characters")
        private String ipAddress;

        /**
         * User agent
         */
        @Size(max = 500, message = "User agent must not exceed 500 characters")
        private String userAgent;

        /**
         * Device Type Enumeration
         */
        public enum DeviceType {
            DESKTOP("Desktop"),
            MOBILE("Mobile"),
            TABLET("Tablet"),
            SMART_TV("Smart TV"),
            UNKNOWN("Unknown");

            private final String displayName;

            DeviceType(String displayName) {
                this.displayName = displayName;
            }

            public String getDisplayName() {
                return displayName;
            }
        }
    }

    // ===========================================
    // Business Logic Methods
    // ===========================================

    /**
     * Checks if passwords match
     */
    public boolean passwordsMatch() {
        return password != null && password.equals(confirmPassword);
    }

    /**
     * Checks if this is an OAuth2 registration
     */
    public boolean isOAuth2Registration() {
        return registrationMethod == RegistrationMethod.OAUTH2 && oauth2Provider != null;
    }

    /**
     * Checks if this is an email registration
     */
    public boolean isEmailRegistration() {
        return registrationMethod == RegistrationMethod.EMAIL;
    }

    /**
     * Checks if this is a phone registration
     */
    public boolean isPhoneRegistration() {
        return registrationMethod == RegistrationMethod.PHONE;
    }

    /**
     * Checks if terms and conditions are accepted
     */
    public boolean isTermsAccepted() {
        return Boolean.TRUE.equals(acceptTerms);
    }

    /**
     * Checks if privacy policy is accepted
     */
    public boolean isPrivacyPolicyAccepted() {
        return Boolean.TRUE.equals(acceptPrivacyPolicy);
    }

    /**
     * Checks if marketing consent is given
     */
    public boolean hasMarketingConsent() {
        return Boolean.TRUE.equals(marketingConsent);
    }

    /**
     * Validates the registration request
     */
    public boolean isValid() {
        if (isOAuth2Registration()) {
            return oauth2Code != null && !oauth2Code.trim().isEmpty() && 
                   isTermsAccepted() && isPrivacyPolicyAccepted();
        } else {
            return username != null && !username.trim().isEmpty() &&
                   email != null && !email.trim().isEmpty() &&
                   password != null && !password.trim().isEmpty() &&
                   firstName != null && !firstName.trim().isEmpty() &&
                   lastName != null && !lastName.trim().isEmpty() &&
                   passwordsMatch() &&
                   isTermsAccepted() && isPrivacyPolicyAccepted();
        }
    }

    /**
     * Gets the full name
     */
    public String getFullName() {
        if (firstName == null && lastName == null) {
            return null;
        }
        if (firstName == null) {
            return lastName;
        }
        if (lastName == null) {
            return firstName;
        }
        return firstName + " " + lastName;
    }

    /**
     * Determines the registration method based on provided data
     */
    public RegistrationMethod determineRegistrationMethod() {
        if (isOAuth2Registration()) {
            return RegistrationMethod.OAUTH2;
        }
        if (phone != null && !phone.trim().isEmpty()) {
            return RegistrationMethod.PHONE;
        }
        return RegistrationMethod.EMAIL;
    }
}
