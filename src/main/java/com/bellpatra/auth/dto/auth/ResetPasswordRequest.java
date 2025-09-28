package com.bellpatra.auth.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Reset Password Request DTO
 * 
 * Handles password reset completion
 * Requires reset token and new password
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    /**
     * Password reset token
     * Received via email or SMS
     */
    @NotBlank(message = "Reset token is required")
    @Size(min = 32, max = 100, message = "Reset token must be between 32 and 100 characters")
    private String resetToken;

    /**
     * New password
     * Must meet security requirements
     */
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
             message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character")
    private String newPassword;

    /**
     * Password confirmation
     * Must match new password
     */
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;

    /**
     * Device information
     */
    private DeviceInfo device;

    /**
     * CAPTCHA token for bot protection
     */
    private String captchaToken;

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
     * Checks if passwords match
     */
    public boolean passwordsMatch() {
        return newPassword != null && newPassword.equals(confirmPassword);
    }

    /**
     * Validates the request
     */
    public boolean isValid() {
        return resetToken != null && !resetToken.trim().isEmpty() &&
               newPassword != null && !newPassword.trim().isEmpty() &&
               confirmPassword != null && !confirmPassword.trim().isEmpty() &&
               passwordsMatch();
    }
}
