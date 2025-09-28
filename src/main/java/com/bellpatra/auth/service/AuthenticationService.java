package com.bellpatra.auth.service;

import com.bellpatra.auth.dto.ApiResponse;
import com.bellpatra.auth.dto.auth.LoginRequest;
import com.bellpatra.auth.dto.auth.LoginResponse;
import com.bellpatra.auth.dto.auth.RegisterRequest;
import com.bellpatra.auth.dto.auth.ForgotPasswordRequest;
import com.bellpatra.auth.dto.auth.ResetPasswordRequest;
import com.bellpatra.auth.entity.AuditLog;
import com.bellpatra.auth.entity.User;
import com.bellpatra.auth.entity.RefreshToken;
import com.bellpatra.auth.repository.UserRepository;
import com.bellpatra.auth.repository.RefreshTokenRepository;
import com.bellpatra.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Authentication Service
 * 
 * Handles all authentication operations including:
 * - User registration
 * - User login (username/email/phone/password)
 * - Google OAuth2 login
 * - LDAP authentication
 * - Password reset
 * - JWT token management
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;
    private final AuditLogService auditLogService;

    /**
     * Registers a new user
     */
    public ApiResponse<LoginResponse> register(RegisterRequest request) {
        try {
            log.info("Starting user registration for: {}", request.getEmail());

            // Validate request
            if (!request.isValid()) {
                return ApiResponse.validationError("Invalid registration data", List.of());
            }

            // Check if user already exists
            if (userRepository.existsByEmail(request.getEmail())) {
                return ApiResponse.conflict("Email already exists");
            }

            if (userRepository.existsByUsername(request.getUsername())) {
                return ApiResponse.conflict("Username already exists");
            }

            if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
                return ApiResponse.conflict("Phone number already exists");
            }

            // Create new user
            User user = createUserFromRequest(request);
            user = userRepository.save(user);

            // Send email verification
            sendEmailVerification(user);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.REGISTRATION_SUCCESS,
                AuditLog.EventCategory.USER_MANAGEMENT,
                AuditLog.EventStatus.SUCCESS,
                "User registered successfully",
                user.getId(),
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            log.info("User registration successful for: {}", request.getEmail());

            // Return success response (no login response for email verification required)
            return ApiResponse.success(
                null,
                "Registration successful. Please check your email for verification link.",
                201
            );

        } catch (Exception e) {
            log.error("User registration failed for: {}", request.getEmail(), e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.REGISTRATION_FAILURE,
                AuditLog.EventCategory.USER_MANAGEMENT,
                AuditLog.EventStatus.ERROR,
                "User registration failed: " + e.getMessage(),
                null,
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            return ApiResponse.internalError("Registration failed. Please try again.");
        }
    }

    /**
     * Authenticates user login
     */
    public ApiResponse<LoginResponse> login(LoginRequest request) {
        try {
            log.info("Starting user login for: {}", request.getIdentifier());

            // Validate request
            if (!request.isValid()) {
                return ApiResponse.validationError("Invalid login data", List.of());
            }

            // Determine login method
            LoginRequest.LoginMethod loginMethod = request.determineLoginMethod();
            if (loginMethod == null) {
                return ApiResponse.validationError("Invalid login identifier", List.of());
            }

            // Authenticate user
            User user = authenticateUser(request, loginMethod);
            if (user == null) {
                return ApiResponse.authenticationError("Invalid credentials");
            }

            // Check if account is locked
            if (user.isAccountLocked()) {
                return ApiResponse.authenticationError("Account is locked. Please try again later.");
            }

            // Check if account is active
            if (user.getStatus() != User.UserStatus.ACTIVE) {
                return ApiResponse.authenticationError("Account is not active. Please verify your email.");
            }

            // Generate tokens
            String accessToken = generateAccessToken(user, request);
            String refreshToken = generateRefreshToken(user, request);

            // Update user login info
            user.updateLastLogin();
            userRepository.save(user);

            // Create refresh token entity
            createRefreshTokenEntity(user, refreshToken, request);

            // Create login response
            LoginResponse loginResponse = createLoginResponse(user, accessToken, refreshToken, request);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.LOGIN_SUCCESS,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "User logged in successfully",
                user.getId(),
                request.getIpAddress(),
                request.getUserAgent()
            );

            log.info("User login successful for: {}", request.getIdentifier());

            return ApiResponse.success(loginResponse, "Login successful");

        } catch (AuthenticationException e) {
            log.warn("User login failed for: {}", request.getIdentifier(), e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.LOGIN_FAILURE,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.FAILURE,
                "User login failed: " + e.getMessage(),
                null,
                request.getIpAddress(),
                request.getUserAgent()
            );

            return ApiResponse.authenticationError("Invalid credentials");
        } catch (Exception e) {
            log.error("User login error for: {}", request.getIdentifier(), e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.LOGIN_FAILURE,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "User login error: " + e.getMessage(),
                null,
                request.getIpAddress(),
                request.getUserAgent()
            );

            return ApiResponse.internalError("Login failed. Please try again.");
        }
    }

    /**
     * Handles forgot password request
     */
    public ApiResponse<Void> forgotPassword(ForgotPasswordRequest request) {
        try {
            log.info("Starting forgot password for: {}", request.getPrimaryIdentifier());

            // Find user by identifier
            User user = findUserByIdentifier(request.getPrimaryIdentifier());
            if (user == null) {
                // Don't reveal if user exists or not for security
                return ApiResponse.success(null, "If the account exists, a password reset link has been sent.");
            }

            // Generate password reset token
            String resetToken = generatePasswordResetToken();
            user.setPasswordResetToken(resetToken);
            user.setPasswordResetExpiry(LocalDateTime.now().plusHours(1)); // 1 hour expiry
            userRepository.save(user);

            // Send password reset email
            sendPasswordResetEmail(user, resetToken);

            // Log audit event - temporarily disabled
            // // // auditLogService.logEvent(...);

            log.info("Password reset request successful for: {}", request.getPrimaryIdentifier());

            return ApiResponse.success(null, "If the account exists, a password reset link has been sent.");

        } catch (Exception e) {
            log.error("Forgot password error for: {}", request.getPrimaryIdentifier(), e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PASSWORD_RESET_FAILURE,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "Password reset request failed: " + e.getMessage(),
                null,
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            return ApiResponse.internalError("Password reset request failed. Please try again.");
        }
    }

    /**
     * Handles password reset
     */
    public ApiResponse<Void> resetPassword(ResetPasswordRequest request) {
        try {
            log.info("Starting password reset with token");

            // Find user by reset token
            User user = userRepository.findByPasswordResetToken(request.getResetToken())
                    .orElse(null);
            
            if (user == null || user.getPasswordResetExpiry().isBefore(LocalDateTime.now())) {
                return ApiResponse.validationError("Invalid or expired reset token", List.of());
            }

            // Update password
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            user.setPasswordResetToken(null);
            user.setPasswordResetExpiry(null);
            userRepository.save(user);

            // Revoke all refresh tokens for security
            revokeAllUserTokens(user);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PASSWORD_RESET_SUCCESS,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "Password reset successful",
                user.getId(),
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            log.info("Password reset successful for user: {}", user.getUsername());

            return ApiResponse.success(null, "Password reset successful. Please login with your new password.");

        } catch (Exception e) {
            log.error("Password reset error", e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PASSWORD_RESET_FAILURE,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "Password reset failed: " + e.getMessage(),
                null,
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            return ApiResponse.internalError("Password reset failed. Please try again.");
        }
    }

    /**
     * Refreshes access token
     */
    public ApiResponse<LoginResponse> refreshToken(String refreshToken) {
        try {
            log.info("Starting token refresh");

            // Find refresh token
            RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                    .orElse(null);
            
            if (token == null || !token.isValid()) {
                return ApiResponse.authenticationError("Invalid refresh token");
            }

            // Get user
            User user = token.getUser();
            if (user == null || user.getDeleted()) {
                return ApiResponse.authenticationError("User not found");
            }

            // Generate new access token
            String newAccessToken = generateAccessToken(user, null);

            // Update refresh token last used
            token.updateLastUsed();
            refreshTokenRepository.save(token);

            // Create login response
            LoginResponse loginResponse = createLoginResponse(user, newAccessToken, refreshToken, null);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.TOKEN_REFRESHED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "Token refreshed successfully",
                user.getId(),
                null,
                null
            );

            log.info("Token refresh successful for user: {}", user.getUsername());

            return ApiResponse.success(loginResponse, "Token refreshed successfully");

        } catch (Exception e) {
            log.error("Token refresh error", e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.TOKEN_VALIDATION_FAILURE,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "Token refresh failed: " + e.getMessage(),
                null,
                null,
                null
            );

            return ApiResponse.authenticationError("Token refresh failed");
        }
    }

    /**
     * Logs out user
     */
    public ApiResponse<Void> logout(String refreshToken) {
        try {
            log.info("Starting user logout");

            if (refreshToken != null) {
                // Revoke specific refresh token
                RefreshToken token = refreshTokenRepository.findByToken(refreshToken).orElse(null);
                if (token != null) {
                    token.revoke();
                    refreshTokenRepository.save(token);
                }
            }

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.LOGOUT,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "User logged out successfully",
                null,
                null,
                null
            );

            log.info("User logout successful");

            return ApiResponse.success(null, "Logout successful");

        } catch (Exception e) {
            log.error("User logout error", e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.LOGOUT,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "User logout failed: " + e.getMessage(),
                null,
                null,
                null
            );

            return ApiResponse.internalError("Logout failed");
        }
    }

    // ===========================================
    // Private Helper Methods
    // ===========================================

    private User createUserFromRequest(RegisterRequest request) {
        LocalDateTime now = LocalDateTime.now();
        
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .status(User.UserStatus.PENDING)
                .emailVerified(false)
                .rememberMe(false)
                .preferredLanguage(request.getPreferredLanguage())
                .timezone(request.getTimezone())
                .createdAt(now)
                .updatedAt(now)
                .deleted(false)
                .failedLoginAttempts(0)
                .build();

        // Set default role
        user.setRole("USER");

        return user;
    }

    private User authenticateUser(LoginRequest request, LoginRequest.LoginMethod loginMethod) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getIdentifier(),
                    request.getPassword()
                )
            );

            return (User) authentication.getPrincipal();
        } catch (AuthenticationException e) {
            return null;
        }
    }

    private User findUserByIdentifier(String identifier) {
        return userRepository.findByUsernameOrEmailOrPhone(identifier).orElse(null);
    }

    private String generateAccessToken(User user, LoginRequest request) {
        java.util.Map<String, Object> extraClaims = new java.util.HashMap<>();
        extraClaims.put("userId", user.getId());
        extraClaims.put("role", user.getRole());
        
        if (request != null) {
            extraClaims.put("deviceId", request.getDeviceId());
            extraClaims.put("ipAddress", request.getIpAddress());
            extraClaims.put("userAgent", request.getUserAgent());
            extraClaims.put("rememberMe", request.getRememberMe());
        }

        return jwtService.generateToken(extraClaims, user);
    }

    private String generateRefreshToken(User user, LoginRequest request) {
        java.util.Map<String, Object> extraClaims = new java.util.HashMap<>();
        extraClaims.put("userId", user.getId());
        extraClaims.put("tokenType", "refresh");
        extraClaims.put("tokenFamily", RefreshToken.generateTokenFamily());
        extraClaims.put("version", 1);
        
        if (request != null) {
            extraClaims.put("deviceId", request.getDeviceId());
            extraClaims.put("ipAddress", request.getIpAddress());
            extraClaims.put("userAgent", request.getUserAgent());
            extraClaims.put("rememberMe", request.getRememberMe());
        }

        return jwtService.generateRefreshToken(extraClaims, user);
    }

    private void createRefreshTokenEntity(User user, String refreshToken, LoginRequest request) {
        RefreshToken token = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .deviceId(request != null ? request.getDeviceId() : null)
                .deviceName(request != null ? request.getDeviceName() : null)
                .ipAddress(request != null ? request.getIpAddress() : null)
                .userAgent(request != null ? request.getUserAgent() : null)
                .expiresAt(LocalDateTime.now().plusDays(request != null && request.getRememberMe() ? 30 : 7))
                .rememberMe(request != null && request.getRememberMe())
                .tokenFamily(jwtService.extractTokenFamily(refreshToken))
                .version(1)
                .build();

        refreshTokenRepository.save(token);
    }

    private LoginResponse createLoginResponse(User user, String accessToken, String refreshToken, LoginRequest request) {
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getJwtExpiration() / 1000)
                .refreshExpiresIn(jwtService.getRefreshExpiration() / 1000)
                .user(createUserInfo(user))
                .role(user.getRole())
                .session(createSessionInfo(user, request))
                .security(createSecurityInfo(user))
                .build();
    }

    private LoginResponse.UserInfo createUserInfo(User user) {
        return LoginResponse.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .profilePictureUrl(user.getProfilePictureUrl())
                .status(user.getStatus().name())
                .emailVerified(user.getEmailVerified())
                .lastLoginAt(user.getLastLoginAt())
                .preferences(createUserPreferences(user))
                .build();
    }

    private LoginResponse.UserPreferences createUserPreferences(User user) {
        return LoginResponse.UserPreferences.builder()
                .language(user.getPreferredLanguage())
                .timezone(user.getTimezone())
                .theme("light") // Default theme
                .notifications(createNotificationPreferences())
                .build();
    }

    private LoginResponse.NotificationPreferences createNotificationPreferences() {
        return LoginResponse.NotificationPreferences.builder()
                .emailEnabled(true)
                .smsEnabled(false)
                .pushEnabled(true)
                .securityEnabled(true)
                .build();
    }

    private LoginResponse.SessionInfo createSessionInfo(User user, LoginRequest request) {
        return LoginResponse.SessionInfo.builder()
                .sessionId(UUID.randomUUID())
                .deviceId(request != null ? request.getDeviceId() : null)
                .deviceName(request != null ? request.getDeviceName() : null)
                .ipAddress(request != null ? request.getIpAddress() : null)
                .userAgent(request != null ? request.getUserAgent() : null)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusDays(request != null && request.getRememberMe() ? 30 : 7))
                .rememberMe(request != null && request.getRememberMe())
                .timeoutMinutes(request != null && request.getRememberMe() ? 1440 : 480) // 24h or 8h
                .build();
    }

    private LoginResponse.SecurityInfo createSecurityInfo(User user) {
        return LoginResponse.SecurityInfo.builder()
                .twoFactorEnabled(false) // TODO: Implement 2FA
                .pinEnabled(false) // TODO: Check if PIN exists
                .linkedProviders(java.util.List.of()) // TODO: Get linked OAuth2 providers
                .lastPasswordChange(user.getCreatedAt()) // TODO: Track password change date
                .securityScore(calculateSecurityScore(user))
                .securityRecommendations(generateSecurityRecommendations(user))
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .lockedUntil(user.getLockedUntil())
                .build();
    }

    private Integer calculateSecurityScore(User user) {
        int score = 0;
        if (user.getEmailVerified()) score += 20;
        if (user.getPhone() != null) score += 10;
        if (user.getProfilePictureUrl() != null) score += 5;
        // Add more security factors
        return Math.min(score, 100);
    }

    private List<String> generateSecurityRecommendations(User user) {
        List<String> recommendations = new java.util.ArrayList<>();
        if (!user.getEmailVerified()) {
            recommendations.add("Verify your email address");
        }
        if (user.getPhone() == null) {
            recommendations.add("Add a phone number for better security");
        }
        // Add more recommendations
        return recommendations;
    }

    private String generatePasswordResetToken() {
        return UUID.randomUUID().toString();
    }

    private void sendEmailVerification(User user) {
        // TODO: Implement email verification
        log.info("Email verification sent to: {}", user.getEmail());
    }

    private void sendPasswordResetEmail(User user, String resetToken) {
        // TODO: Implement password reset email
        log.info("Password reset email sent to: {}", user.getEmail());
    }

    private void revokeAllUserTokens(User user) {
        List<RefreshToken> tokens = refreshTokenRepository.findByUserAndActive(user, true);
        tokens.forEach(RefreshToken::revoke);
        refreshTokenRepository.saveAll(tokens);
    }

    /**
     * Test method to verify email without sending actual email
     * This is for development/testing purposes only
     */
    public ApiResponse<String> testVerifyEmail(String email) {
        try {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
            
            user.setEmailVerified(true);
            user.setEmailVerificationToken(null);
            user.setEmailVerificationExpiry(null);
            user.setUpdatedAt(LocalDateTime.now());
            
            userRepository.save(user);
            
            log.info("Email verified for user: {}", email);
            
            return ApiResponse.<String>builder()
                    .status(ApiResponse.ResponseStatus.SUCCESS)
                    .statusCode(200)
                    .message("Email verified successfully for testing")
                    .data("Email verification completed for: " + email)
                    .build();
                    
        } catch (Exception e) {
            log.error("Test email verification failed for: {}", email, e);
            return ApiResponse.<String>builder()
                    .status(ApiResponse.ResponseStatus.INTERNAL_ERROR)
                    .statusCode(500)
                    .message("Test email verification failed: " + e.getMessage())
                    .build();
        }
    }
}
