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
 * Forgot Password Request DTO
 * 
 * Handles password reset initiation
 * Supports email and phone-based reset
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordRequest {

    /**
     * Email address for password reset
     * Required for email-based reset
     */
    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    /**
     * Phone number for password reset
     * Required for SMS-based reset
     */
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid")
    @Size(max = 15, message = "Phone number must not exceed 15 characters")
    private String phone;

    /**
     * Username for password reset
     * Alternative identifier
     */
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    private String username;

    /**
     * Reset method preference
     */
    @Builder.Default
    private ResetMethod resetMethod = ResetMethod.EMAIL;

    /**
     * CAPTCHA token for bot protection
     */
    private String captchaToken;

    /**
     * Device information
     */
    private DeviceInfo device;

    /**
     * Reset Method Enumeration
     */
    public enum ResetMethod {
        EMAIL("Email"),
        SMS("SMS"),
        BOTH("Both Email and SMS");

        private final String displayName;

        ResetMethod(String displayName) {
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
         * IP address
         */
        @Size(max = 45, message = "IP address must not exceed 45 characters")
        private String ipAddress;

        /**
         * User agent
         */
        @Size(max = 500, message = "User agent must not exceed 500 characters")
        private String userAgent;
    }

    // ===========================================
    // Business Logic Methods
    // ===========================================

    /**
     * Checks if this is an email-based reset
     */
    public boolean isEmailReset() {
        return email != null && !email.trim().isEmpty();
    }

    /**
     * Checks if this is a phone-based reset
     */
    public boolean isPhoneReset() {
        return phone != null && !phone.trim().isEmpty();
    }

    /**
     * Checks if this is a username-based reset
     */
    public boolean isUsernameReset() {
        return username != null && !username.trim().isEmpty();
    }

    /**
     * Gets the primary identifier for reset
     */
    public String getPrimaryIdentifier() {
        if (isEmailReset()) {
            return email;
        }
        if (isPhoneReset()) {
            return phone;
        }
        if (isUsernameReset()) {
            return username;
        }
        return null;
    }

    /**
     * Determines the reset method based on provided data
     */
    public ResetMethod determineResetMethod() {
        if (isEmailReset() && isPhoneReset()) {
            return ResetMethod.BOTH;
        }
        if (isEmailReset()) {
            return ResetMethod.EMAIL;
        }
        if (isPhoneReset()) {
            return ResetMethod.SMS;
        }
        return resetMethod;
    }

    /**
     * Validates the request
     */
    public boolean isValid() {
        return (isEmailReset() || isPhoneReset() || isUsernameReset()) &&
               (email == null || email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) &&
               (phone == null || phone.matches("^\\+?[1-9]\\d{1,14}$"));
    }
}
