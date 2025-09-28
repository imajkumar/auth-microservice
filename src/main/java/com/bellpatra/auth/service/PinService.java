package com.bellpatra.auth.service;

import com.bellpatra.auth.dto.ApiResponse;
import com.bellpatra.auth.dto.pin.PinRequest;
import com.bellpatra.auth.entity.AuditLog;
import com.bellpatra.auth.entity.Pin;
import com.bellpatra.auth.entity.User;
import com.bellpatra.auth.repository.PinRepository;
import com.bellpatra.auth.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * PIN Service
 * 
 * Handles 4-digit PIN operations for system lock/unlock
 * Provides PIN management and validation functionality
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PinService {

    private final PinRepository pinRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    /**
     * Creates a new PIN for the user
     */
    public ApiResponse<Void> createPin(PinRequest request) {
        try {
            log.info("Creating PIN for user");

            // Validate PIN format
            if (!request.isValidPinFormat()) {
                return ApiResponse.validationError("Invalid PIN format", List.of());
            }

            // Get current user
            User user = getCurrentUser();
            if (user == null) {
                return ApiResponse.authenticationError("User not authenticated");
            }

            // Check if PIN already exists
            if (pinRepository.existsByUserAndActive(user, true)) {
                return ApiResponse.conflict("PIN already exists for this user");
            }

            // Create PIN entity
            Pin pin = Pin.builder()
                    .user(user)
                    .hashedPin(hashPin(request.getPin()))
                    .deviceId(request.getDevice() != null ? request.getDevice().getDeviceId() : null)
                    .deviceName(request.getDevice() != null ? request.getDevice().getDeviceName() : null)
                    .ipAddress(request.getDevice() != null ? request.getDevice().getIpAddress() : null)
                    .userAgent(request.getDevice() != null ? request.getDevice().getUserAgent() : null)
                    .expiresAt(LocalDateTime.now().plusDays(90)) // 90 days expiry
                    .purpose(Pin.PinPurpose.SYSTEM_LOCK)
                    .build();

            pinRepository.save(pin);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_CREATED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "PIN created successfully",
                user.getId(),
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            log.info("PIN created successfully for user: {}", user.getUsername());

            return ApiResponse.success(null, "PIN created successfully");

        } catch (Exception e) {
            log.error("Failed to create PIN", e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_CREATED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "PIN creation failed: " + e.getMessage(),
                null,
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            return ApiResponse.internalError("Failed to create PIN");
        }
    }

    /**
     * Updates the user's PIN
     */
    public ApiResponse<Void> updatePin(PinRequest request) {
        try {
            log.info("Updating PIN for user");

            // Validate PIN format
            if (!request.isValidPinFormat()) {
                return ApiResponse.validationError("Invalid PIN format", List.of());
            }

            // Get current user
            User user = getCurrentUser();
            if (user == null) {
                return ApiResponse.authenticationError("User not authenticated");
            }

            // Find existing PIN
            Pin pin = pinRepository.findByUserAndActive(user, true).orElse(null);
            if (pin == null) {
                return ApiResponse.notFound("PIN not found");
            }

            // Check if PIN is locked
            if (pin.isLocked()) {
                return ApiResponse.validationError("PIN is locked", List.of());
            }

            // Update PIN
            pin.updatePin(request.getPin());
            pinRepository.save(pin);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_UPDATED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "PIN updated successfully",
                user.getId(),
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            log.info("PIN updated successfully for user: {}", user.getUsername());

            return ApiResponse.success(null, "PIN updated successfully");

        } catch (Exception e) {
            log.error("Failed to update PIN", e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_UPDATED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "PIN update failed: " + e.getMessage(),
                null,
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            return ApiResponse.internalError("Failed to update PIN");
        }
    }

    /**
     * Validates the user's PIN
     */
    public ApiResponse<Void> validatePin(PinRequest request) {
        try {
            log.info("Validating PIN for user");

            // Get current user
            User user = getCurrentUser();
            if (user == null) {
                return ApiResponse.authenticationError("User not authenticated");
            }

            // Find PIN
            Pin pin = pinRepository.findByUserAndActive(user, true).orElse(null);
            if (pin == null) {
                return ApiResponse.notFound("PIN not found");
            }

            // Check if PIN is locked
            if (pin.isLocked()) {
                return ApiResponse.validationError("PIN is locked", List.of());
            }

            // Check if PIN is expired
            if (pin.isExpired()) {
                return ApiResponse.validationError("PIN is expired", List.of());
            }

            // Validate PIN
            if (!pin.validatePin(request.getPin())) {
                // Log audit event
                auditLogService.logEvent(
                    AuditLog.EventType.PIN_VALIDATION_FAILURE,
                    AuditLog.EventCategory.AUTHENTICATION,
                    AuditLog.EventStatus.FAILURE,
                    "PIN validation failed",
                    user.getId(),
                    request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                    request.getDevice() != null ? request.getDevice().getUserAgent() : null
                );

                return ApiResponse.authenticationError("Invalid PIN");
            }

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_VALIDATION_SUCCESS,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "PIN validation successful",
                user.getId(),
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            log.info("PIN validation successful for user: {}", user.getUsername());

            return ApiResponse.success(null, "PIN validation successful");

        } catch (Exception e) {
            log.error("Failed to validate PIN", e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_VALIDATION_FAILURE,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "PIN validation failed: " + e.getMessage(),
                null,
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            return ApiResponse.internalError("Failed to validate PIN");
        }
    }

    /**
     * Deletes the user's PIN
     */
    public ApiResponse<Void> deletePin(PinRequest request) {
        try {
            log.info("Deleting PIN for user");

            // Get current user
            User user = getCurrentUser();
            if (user == null) {
                return ApiResponse.authenticationError("User not authenticated");
            }

            // Find PIN
            Pin pin = pinRepository.findByUserAndActive(user, true).orElse(null);
            if (pin == null) {
                return ApiResponse.notFound("PIN not found");
            }

            // Validate PIN before deletion
            if (!pin.validatePin(request.getPin())) {
                return ApiResponse.authenticationError("Invalid PIN");
            }

            // Soft delete PIN
            pin.softDelete(user.getUsername());
            pinRepository.save(pin);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_DELETED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "PIN deleted successfully",
                user.getId(),
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            log.info("PIN deleted successfully for user: {}", user.getUsername());

            return ApiResponse.success(null, "PIN deleted successfully");

        } catch (Exception e) {
            log.error("Failed to delete PIN", e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_DELETED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "PIN deletion failed: " + e.getMessage(),
                null,
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            return ApiResponse.internalError("Failed to delete PIN");
        }
    }

    /**
     * Unlocks the system using PIN
     */
    public ApiResponse<Void> unlockWithPin(PinRequest request) {
        try {
            log.info("Unlocking system with PIN");

            // Get current user
            User user = getCurrentUser();
            if (user == null) {
                return ApiResponse.authenticationError("User not authenticated");
            }

            // Find PIN
            Pin pin = pinRepository.findByUserAndActive(user, true).orElse(null);
            if (pin == null) {
                return ApiResponse.notFound("PIN not found");
            }

            // Check if PIN is locked
            if (pin.isLocked()) {
                return ApiResponse.validationError("PIN is locked", List.of());
            }

            // Check if PIN is expired
            if (pin.isExpired()) {
                return ApiResponse.validationError("PIN is expired", List.of());
            }

            // Validate PIN
            if (!pin.validatePin(request.getPin())) {
                // Log audit event
                auditLogService.logEvent(
                    AuditLog.EventType.PIN_VALIDATION_FAILURE,
                    AuditLog.EventCategory.AUTHENTICATION,
                    AuditLog.EventStatus.FAILURE,
                    "System unlock failed - invalid PIN",
                    user.getId(),
                    request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                    request.getDevice() != null ? request.getDevice().getUserAgent() : null
                );

                return ApiResponse.authenticationError("Invalid PIN");
            }

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_VALIDATION_SUCCESS,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "System unlocked successfully",
                user.getId(),
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            log.info("System unlocked successfully for user: {}", user.getUsername());

            return ApiResponse.success(null, "System unlocked successfully");

        } catch (Exception e) {
            log.error("Failed to unlock system with PIN", e);
            
            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_VALIDATION_FAILURE,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.ERROR,
                "System unlock failed: " + e.getMessage(),
                null,
                request.getDevice() != null ? request.getDevice().getIpAddress() : null,
                request.getDevice() != null ? request.getDevice().getUserAgent() : null
            );

            return ApiResponse.internalError("Failed to unlock system");
        }
    }

    /**
     * Gets the user's PIN status
     */
    public ApiResponse<PinStatusResponse> getPinStatus() {
        try {
            log.info("Getting PIN status for user");

            // Get current user
            User user = getCurrentUser();
            if (user == null) {
                return ApiResponse.authenticationError("User not authenticated");
            }

            // Find PIN
            Pin pin = pinRepository.findByUserAndActive(user, true).orElse(null);
            if (pin == null) {
                PinStatusResponse status = new PinStatusResponse();
                status.setPinSet(false);
                status.setStatus("NOT_SET");
                return ApiResponse.success(status, "PIN status retrieved");
            }

            // Create status response
            PinStatusResponse status = new PinStatusResponse();
            status.setPinSet(true);
            status.setPinLocked(pin.isLocked());
            status.setPinExpired(pin.isExpired());
            status.setFailedAttempts(pin.getFailedAttempts());
            status.setMaxFailedAttempts(pin.getMaxFailedAttempts());
            status.setLockedUntil(pin.getLockedUntil());
            status.setLastUsedAt(pin.getLastUsedAt());
            status.setCreatedAt(pin.getCreatedAt());
            status.setStatus(pin.getStatus().name());

            return ApiResponse.success(status, "PIN status retrieved");

        } catch (Exception e) {
            log.error("Failed to get PIN status", e);
            return ApiResponse.internalError("Failed to get PIN status");
        }
    }

    /**
     * Resets the user's PIN (admin function)
     */
    public ApiResponse<Void> resetPin(UUID userId) {
        try {
            log.info("Resetting PIN for user: {}", userId);

            // Find user
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                return ApiResponse.notFound("User not found");
            }

            // Find PIN
            Pin pin = pinRepository.findByUserAndActive(user, true).orElse(null);
            if (pin == null) {
                return ApiResponse.notFound("PIN not found");
            }

            // Soft delete PIN
            pin.softDelete("ADMIN");
            pinRepository.save(pin);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_DELETED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "PIN reset by admin",
                userId,
                null,
                null
            );

            log.info("PIN reset successfully for user: {}", user.getUsername());

            return ApiResponse.success(null, "PIN reset successfully");

        } catch (Exception e) {
            log.error("Failed to reset PIN for user: {}", userId, e);
            return ApiResponse.internalError("Failed to reset PIN");
        }
    }

    /**
     * Unlocks a locked PIN (admin function)
     */
    public ApiResponse<Void> unlockPin(UUID userId) {
        try {
            log.info("Unlocking PIN for user: {}", userId);

            // Find user
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                return ApiResponse.notFound("User not found");
            }

            // Find PIN
            Pin pin = pinRepository.findByUserAndActive(user, true).orElse(null);
            if (pin == null) {
                return ApiResponse.notFound("PIN not found");
            }

            // Unlock PIN
            pin.unlockPin();
            pinRepository.save(pin);

            // Log audit event
            auditLogService.logEvent(
                AuditLog.EventType.PIN_UNLOCKED,
                AuditLog.EventCategory.AUTHENTICATION,
                AuditLog.EventStatus.SUCCESS,
                "PIN unlocked by admin",
                userId,
                null,
                null
            );

            log.info("PIN unlocked successfully for user: {}", user.getUsername());

            return ApiResponse.success(null, "PIN unlocked successfully");

        } catch (Exception e) {
            log.error("Failed to unlock PIN for user: {}", userId, e);
            return ApiResponse.internalError("Failed to unlock PIN");
        }
    }

    /**
     * Gets the user's PIN history
     */
    public ApiResponse<PinHistoryResponse> getPinHistory() {
        try {
            log.info("Getting PIN history for user");

            // Get current user
            User user = getCurrentUser();
            if (user == null) {
                return ApiResponse.authenticationError("User not authenticated");
            }

            // Find PIN history
            List<Pin> pins = pinRepository.findByUserAndExpiryRange(user, LocalDateTime.now().minusMonths(6), LocalDateTime.now());
            
            // Create history response
            PinHistoryResponse response = new PinHistoryResponse();
            List<PinHistoryResponse.PinHistoryItem> history = pins.stream()
                    .map(pin -> {
                        PinHistoryResponse.PinHistoryItem item = new PinHistoryResponse.PinHistoryItem();
                        item.setAction("PIN_" + pin.getStatus().name());
                        item.setDeviceId(pin.getDeviceId());
                        item.setDeviceName(pin.getDeviceName());
                        item.setIpAddress(pin.getIpAddress());
                        item.setTimestamp(pin.getCreatedAt());
                        item.setSuccess(pin.getStatus() == Pin.PinStatus.ACTIVE);
                        return item;
                    })
                    .toList();
            
            response.setHistory(history);

            return ApiResponse.success(response, "PIN history retrieved");

        } catch (Exception e) {
            log.error("Failed to get PIN history", e);
            return ApiResponse.internalError("Failed to get PIN history");
        }
    }

    // ===========================================
    // Private Helper Methods
    // ===========================================

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return (User) authentication.getPrincipal();
        }
        return null;
    }

    private String hashPin(String pin) {
        // TODO: Implement proper password hashing (BCrypt, Argon2, etc.)
        // For now, using simple hash for demonstration
        return String.valueOf(pin.hashCode());
    }

    /**
     * PIN Status Response DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PinStatusResponse {
        private boolean pinSet;
        private boolean pinLocked;
        private boolean pinExpired;
        private int failedAttempts;
        private int maxFailedAttempts;
        private LocalDateTime lockedUntil;
        private LocalDateTime lastUsedAt;
        private LocalDateTime createdAt;
        private String status;
    }

    /**
     * PIN History Response DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PinHistoryResponse {
        private List<PinHistoryItem> history;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PinHistoryItem {
            private String action;
            private String deviceId;
            private String deviceName;
            private String ipAddress;
            private LocalDateTime timestamp;
            private boolean success;
        }
    }
}
