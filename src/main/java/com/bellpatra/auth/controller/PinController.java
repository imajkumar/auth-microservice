package com.bellpatra.auth.controller;

import com.bellpatra.auth.dto.ApiResponse;
import com.bellpatra.auth.dto.pin.PinRequest;
import com.bellpatra.auth.service.PinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * PIN Controller
 * 
 * Handles 4-digit PIN operations for system lock/unlock
 * Provides PIN management functionality
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/pin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "PIN Management", description = "4-digit PIN management APIs")
public class PinController {

    private final PinService pinService;

    /**
     * Create PIN
     * 
     * Creates a new 4-digit PIN for the user
     * Used for system lock/unlock functionality
     */
    @PostMapping("/create")
    @Operation(summary = "Create PIN", description = "Creates a new 4-digit PIN for the user")
    public ResponseEntity<ApiResponse<Void>> createPin(@Valid @RequestBody PinRequest request) {
        log.info("Received create PIN request");
        
        ApiResponse<Void> response = pinService.createPin(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Update PIN
     * 
     * Updates the user's 4-digit PIN
     * Requires current PIN for verification
     */
    @PutMapping("/update")
    @Operation(summary = "Update PIN", description = "Updates the user's 4-digit PIN")
    public ResponseEntity<ApiResponse<Void>> updatePin(@Valid @RequestBody PinRequest request) {
        log.info("Received update PIN request");
        
        ApiResponse<Void> response = pinService.updatePin(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Validate PIN
     * 
     * Validates the user's 4-digit PIN
     * Used for system unlock
     */
    @PostMapping("/validate")
    @Operation(summary = "Validate PIN", description = "Validates the user's 4-digit PIN")
    public ResponseEntity<ApiResponse<Void>> validatePin(@Valid @RequestBody PinRequest request) {
        log.info("Received validate PIN request");
        
        ApiResponse<Void> response = pinService.validatePin(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Delete PIN
     * 
     * Deletes the user's 4-digit PIN
     * Requires current PIN for verification
     */
    @DeleteMapping("/delete")
    @Operation(summary = "Delete PIN", description = "Deletes the user's 4-digit PIN")
    public ResponseEntity<ApiResponse<Void>> deletePin(@Valid @RequestBody PinRequest request) {
        log.info("Received delete PIN request");
        
        ApiResponse<Void> response = pinService.deletePin(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Unlock with PIN
     * 
     * Unlocks the system using 4-digit PIN
     * Used for system unlock functionality
     */
    @PostMapping("/unlock")
    @Operation(summary = "Unlock with PIN", description = "Unlocks the system using 4-digit PIN")
    public ResponseEntity<ApiResponse<Void>> unlockWithPin(@Valid @RequestBody PinRequest request) {
        log.info("Received unlock with PIN request");
        
        ApiResponse<Void> response = pinService.unlockWithPin(request);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get PIN Status
     * 
     * Retrieves the user's PIN status
     * Shows if PIN is set, locked, etc.
     */
    @GetMapping("/status")
    @Operation(summary = "Get PIN status", description = "Retrieves the user's PIN status")
    public ResponseEntity<ApiResponse<PinService.PinStatusResponse>> getPinStatus() {
        log.info("Received get PIN status request");
        
        ApiResponse<PinService.PinStatusResponse> response = pinService.getPinStatus();
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Reset PIN
     * 
     * Resets the user's PIN (admin function)
     * Requires admin privileges
     */
    @PostMapping("/reset")
    @Operation(summary = "Reset PIN", description = "Resets the user's PIN (admin function)")
    public ResponseEntity<ApiResponse<Void>> resetPin(@RequestParam UUID userId) {
        log.info("Received reset PIN request for user: {}", userId);
        
        ApiResponse<Void> response = pinService.resetPin(userId);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Unlock PIN
     * 
     * Unlocks a locked PIN (admin function)
     * Requires admin privileges
     */
    @PostMapping("/unlock-admin")
    @Operation(summary = "Unlock PIN", description = "Unlocks a locked PIN (admin function)")
    public ResponseEntity<ApiResponse<Void>> unlockPin(@RequestParam UUID userId) {
        log.info("Received unlock PIN request for user: {}", userId);
        
        ApiResponse<Void> response = pinService.unlockPin(userId);
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get PIN History
     * 
     * Retrieves the user's PIN history
     * Shows PIN creation, updates, and usage
     */
    @GetMapping("/history")
    @Operation(summary = "Get PIN history", description = "Retrieves the user's PIN history")
    public ResponseEntity<ApiResponse<PinService.PinHistoryResponse>> getPinHistory() {
        log.info("Received get PIN history request");
        
        ApiResponse<PinService.PinHistoryResponse> response = pinService.getPinHistory();
        
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    // ===========================================
    // DTOs for Future Implementation
    // ===========================================

    public static class PinStatusResponse {
        private Boolean pinSet;
        private Boolean pinLocked;
        private Boolean pinExpired;
        private Integer failedAttempts;
        private Integer maxFailedAttempts;
        private java.time.LocalDateTime lockedUntil;
        private java.time.LocalDateTime lastUsedAt;
        private java.time.LocalDateTime createdAt;
        private String status;

        // Getters and setters
        public Boolean getPinSet() { return pinSet; }
        public void setPinSet(Boolean pinSet) { this.pinSet = pinSet; }
        public Boolean getPinLocked() { return pinLocked; }
        public void setPinLocked(Boolean pinLocked) { this.pinLocked = pinLocked; }
        public Boolean getPinExpired() { return pinExpired; }
        public void setPinExpired(Boolean pinExpired) { this.pinExpired = pinExpired; }
        public Integer getFailedAttempts() { return failedAttempts; }
        public void setFailedAttempts(Integer failedAttempts) { this.failedAttempts = failedAttempts; }
        public Integer getMaxFailedAttempts() { return maxFailedAttempts; }
        public void setMaxFailedAttempts(Integer maxFailedAttempts) { this.maxFailedAttempts = maxFailedAttempts; }
        public java.time.LocalDateTime getLockedUntil() { return lockedUntil; }
        public void setLockedUntil(java.time.LocalDateTime lockedUntil) { this.lockedUntil = lockedUntil; }
        public java.time.LocalDateTime getLastUsedAt() { return lastUsedAt; }
        public void setLastUsedAt(java.time.LocalDateTime lastUsedAt) { this.lastUsedAt = lastUsedAt; }
        public java.time.LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class PinHistoryResponse {
        private java.util.List<PinHistoryItem> history;

        // Getters and setters
        public java.util.List<PinHistoryItem> getHistory() { return history; }
        public void setHistory(java.util.List<PinHistoryItem> history) { this.history = history; }

        public static class PinHistoryItem {
            private String action;
            private String deviceId;
            private String deviceName;
            private String ipAddress;
            private java.time.LocalDateTime timestamp;
            private Boolean success;

            // Getters and setters
            public String getAction() { return action; }
            public void setAction(String action) { this.action = action; }
            public String getDeviceId() { return deviceId; }
            public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
            public String getDeviceName() { return deviceName; }
            public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
            public String getIpAddress() { return ipAddress; }
            public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
            public java.time.LocalDateTime getTimestamp() { return timestamp; }
            public void setTimestamp(java.time.LocalDateTime timestamp) { this.timestamp = timestamp; }
            public Boolean getSuccess() { return success; }
            public void setSuccess(Boolean success) { this.success = success; }
        }
    }
}
