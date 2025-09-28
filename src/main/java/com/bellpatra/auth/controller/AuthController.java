package com.bellpatra.auth.controller;

import com.bellpatra.auth.dto.ApiResponse;
import com.bellpatra.auth.dto.auth.LoginRequest;
import com.bellpatra.auth.dto.auth.LoginResponse;
import com.bellpatra.auth.dto.auth.RegisterRequest;
import com.bellpatra.auth.dto.auth.ForgotPasswordRequest;
import com.bellpatra.auth.dto.auth.ResetPasswordRequest;
import com.bellpatra.auth.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Authentication Controller
 * 
 * Handles all authentication-related REST endpoints
 * Provides comprehensive authentication functionality
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication management APIs")
public class AuthController {

    private final AuthenticationService authenticationService;

    /**
     * User Registration
     * 
     * Registers a new user in the system
     * Supports multiple registration methods
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account with email verification")
    public ResponseEntity<ApiResponse<LoginResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Received registration request for: {}", request.getEmail());
        
        ApiResponse<LoginResponse> response = authenticationService.register(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * User Login
     * 
     * Authenticates user login
     * Supports username/email/phone + password
     * Supports Google OAuth2
     * Supports LDAP (future)
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates user with username/email/phone and password")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Received login request for: {}", request.getIdentifier());
        
        ApiResponse<LoginResponse> response = authenticationService.login(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Forgot Password
     * 
     * Initiates password reset process
     * Sends reset link via email
     */
    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot password", description = "Initiates password reset process")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        log.info("Received forgot password request for: {}", request.getPrimaryIdentifier());
        
        ApiResponse<Void> response = authenticationService.forgotPassword(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Reset Password
     * 
     * Completes password reset process
     * Requires valid reset token
     */
    @PostMapping("/reset-password")
    @Operation(summary = "Reset password", description = "Resets user password using reset token")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        log.info("Received password reset request");
        
        ApiResponse<Void> response = authenticationService.resetPassword(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Refresh Token
     * 
     * Refreshes access token using refresh token
     * Extends user session
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh token", description = "Refreshes access token using refresh token")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@RequestParam String refreshToken) {
        log.info("Received token refresh request");
        
        ApiResponse<LoginResponse> response = authenticationService.refreshToken(refreshToken);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * User Logout
     * 
     * Logs out user and revokes tokens
     * Clears user session
     */
    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logs out user and revokes tokens")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestParam(required = false) String refreshToken) {
        log.info("Received logout request");
        
        ApiResponse<Void> response = authenticationService.logout(refreshToken);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Email Verification
     * 
     * Verifies user email address
     * Activates user account
     */
    @GetMapping("/verify-email")
    @Operation(summary = "Verify email", description = "Verifies user email address")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@RequestParam String token) {
        log.info("Received email verification request");
        
        // TODO: Implement email verification
        ApiResponse<Void> response = ApiResponse.success(null, "Email verification not implemented yet");
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Resend Email Verification
     * 
     * Resends email verification link
     * For users who didn't receive the initial email
     */
    @PostMapping("/resend-verification")
    @Operation(summary = "Resend email verification", description = "Resends email verification link")
    public ResponseEntity<ApiResponse<Void>> resendVerification(@RequestParam String email) {
        log.info("Received resend verification request for: {}", email);
        
        // TODO: Implement resend verification
        ApiResponse<Void> response = ApiResponse.success(null, "Resend verification not implemented yet");
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Change Password
     * 
     * Changes user password
     * Requires current password
     */
    @PostMapping("/change-password")
    @Operation(summary = "Change password", description = "Changes user password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@RequestBody ChangePasswordRequest request) {
        log.info("Received change password request");
        
        // TODO: Implement change password
        ApiResponse<Void> response = ApiResponse.success(null, "Change password not implemented yet");
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get User Profile
     * 
     * Retrieves current user profile
     * Requires authentication
     */
    @GetMapping("/profile")
    @Operation(summary = "Get user profile", description = "Retrieves current user profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile() {
        log.info("Received get profile request");
        
        // TODO: Implement get profile
        ApiResponse<UserProfileResponse> response = ApiResponse.success(null, "Get profile not implemented yet");
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Update User Profile
     * 
     * Updates user profile information
     * Requires authentication
     */
    @PutMapping("/profile")
    @Operation(summary = "Update user profile", description = "Updates user profile information")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(@RequestBody UpdateProfileRequest request) {
        log.info("Received update profile request");
        
        // TODO: Implement update profile
        ApiResponse<UserProfileResponse> response = ApiResponse.success(null, "Update profile not implemented yet");
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get User Sessions
     * 
     * Retrieves user's active sessions
     * Requires authentication
     */
    @GetMapping("/sessions")
    @Operation(summary = "Get user sessions", description = "Retrieves user's active sessions")
    public ResponseEntity<ApiResponse<SessionListResponse>> getSessions() {
        log.info("Received get sessions request");
        
        // TODO: Implement get sessions
        ApiResponse<SessionListResponse> response = ApiResponse.success(null, "Get sessions not implemented yet");
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Revoke Session
     * 
     * Revokes a specific user session
     * Requires authentication
     */
    @DeleteMapping("/sessions/{sessionId}")
    @Operation(summary = "Revoke session", description = "Revokes a specific user session")
    public ResponseEntity<ApiResponse<Void>> revokeSession(@PathVariable String sessionId) {
        log.info("Received revoke session request for: {}", sessionId);
        
        // TODO: Implement revoke session
        ApiResponse<Void> response = ApiResponse.success(null, "Revoke session not implemented yet");
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Revoke All Sessions
     * 
     * Revokes all user sessions
     * Requires authentication
     */
    @DeleteMapping("/sessions")
    @Operation(summary = "Revoke all sessions", description = "Revokes all user sessions")
    public ResponseEntity<ApiResponse<Void>> revokeAllSessions() {
        log.info("Received revoke all sessions request");
        
        // TODO: Implement revoke all sessions
        ApiResponse<Void> response = ApiResponse.success(null, "Revoke all sessions not implemented yet");
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    // ===========================================
    // DTOs for Future Implementation
    // ===========================================

    public static class ChangePasswordRequest {
        private String currentPassword;
        private String newPassword;
        private String confirmPassword;

        // Getters and setters
        public String getCurrentPassword() { return currentPassword; }
        public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    }

    public static class UserProfileResponse {
        private UUID id;
        private String username;
        private String email;
        private String phone;
        private String firstName;
        private String lastName;
        private String profilePictureUrl;
        private String status;
        private Boolean emailVerified;
        private String preferredLanguage;
        private String timezone;

        // Getters and setters
        public UUID getId() { return id; }
        public void setId(UUID id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getProfilePictureUrl() { return profilePictureUrl; }
        public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Boolean getEmailVerified() { return emailVerified; }
        public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }
        public String getPreferredLanguage() { return preferredLanguage; }
        public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
        public String getTimezone() { return timezone; }
        public void setTimezone(String timezone) { this.timezone = timezone; }
    }

    public static class UpdateProfileRequest {
        private String firstName;
        private String lastName;
        private String phone;
        private String profilePictureUrl;
        private String preferredLanguage;
        private String timezone;

        // Getters and setters
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getProfilePictureUrl() { return profilePictureUrl; }
        public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }
        public String getPreferredLanguage() { return preferredLanguage; }
        public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
        public String getTimezone() { return timezone; }
        public void setTimezone(String timezone) { this.timezone = timezone; }
    }

    public static class SessionListResponse {
        private java.util.List<SessionInfo> sessions;

        // Getters and setters
        public java.util.List<SessionInfo> getSessions() { return sessions; }
        public void setSessions(java.util.List<SessionInfo> sessions) { this.sessions = sessions; }

        public static class SessionInfo {
            private String sessionId;
            private String deviceId;
            private String deviceName;
            private String ipAddress;
            private String userAgent;
            private java.time.LocalDateTime createdAt;
            private java.time.LocalDateTime lastUsedAt;
            private java.time.LocalDateTime expiresAt;
            private Boolean active;

            // Getters and setters
            public String getSessionId() { return sessionId; }
            public void setSessionId(String sessionId) { this.sessionId = sessionId; }
            public String getDeviceId() { return deviceId; }
            public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
            public String getDeviceName() { return deviceName; }
            public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
            public String getIpAddress() { return ipAddress; }
            public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
            public String getUserAgent() { return userAgent; }
            public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
            public java.time.LocalDateTime getCreatedAt() { return createdAt; }
            public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
            public java.time.LocalDateTime getLastUsedAt() { return lastUsedAt; }
            public void setLastUsedAt(java.time.LocalDateTime lastUsedAt) { this.lastUsedAt = lastUsedAt; }
            public java.time.LocalDateTime getExpiresAt() { return expiresAt; }
            public void setExpiresAt(java.time.LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
            public Boolean getActive() { return active; }
            public void setActive(Boolean active) { this.active = active; }
        }
    }

    /**
     * Test Endpoint - Verify Email Without Email (Development Only)
     * 
     * This endpoint allows manual email verification for testing purposes
     * Should be removed in production
     */
    @PostMapping("/test/verify-email")
    @Operation(summary = "Test email verification", description = "Manually verify email for testing (Development only)")
    public ResponseEntity<ApiResponse<String>> testVerifyEmail(@RequestParam String email) {
        log.info("Test email verification for: {}", email);
        
        try {
            ApiResponse<String> response = authenticationService.testVerifyEmail(email);
            return ResponseEntity.status(response.getStatusCode()).body(response);
        } catch (Exception e) {
            log.error("Test email verification failed for: {}", email, e);
            ApiResponse<String> errorResponse = ApiResponse.<String>builder()
                    .status(ApiResponse.ResponseStatus.INTERNAL_ERROR)
                    .statusCode(500)
                    .message("Test email verification failed: " + e.getMessage())
                    .build();
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
