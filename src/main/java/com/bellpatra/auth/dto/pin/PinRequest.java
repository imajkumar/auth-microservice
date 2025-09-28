package com.bellpatra.auth.dto.pin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PIN Request DTO
 * 
 * Handles 4-digit PIN operations
 * Used for system lock/unlock functionality
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PinRequest {

    /**
     * 4-digit PIN
     * Must be exactly 4 digits
     */
    @NotBlank(message = "PIN is required")
    @Pattern(regexp = "^\\d{4}$", message = "PIN must be exactly 4 digits")
    private String pin;

    /**
     * PIN operation type
     */
    @Builder.Default
    private PinOperation operation = PinOperation.VALIDATE;

    /**
     * Device information
     */
    private DeviceInfo device;

    /**
     * PIN Operation Enumeration
     */
    public enum PinOperation {
        CREATE("Create PIN"),
        UPDATE("Update PIN"),
        VALIDATE("Validate PIN"),
        DELETE("Delete PIN"),
        UNLOCK("Unlock with PIN");

        private final String displayName;

        PinOperation(String displayName) {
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
     * Validates PIN format
     */
    public boolean isValidPinFormat() {
        return pin != null && 
               pin.matches("^\\d{4}$") && 
               !pin.matches("(\\d)\\1{3}") && // Not all same digits
               !pin.matches("0123|1234|2345|3456|4567|5678|6789|7890|8901|9012") && // Not sequential
               !pin.matches("9876|8765|7654|6543|5432|4321|3210|2109|1098|0987"); // Not reverse sequential
    }

    /**
     * Checks if this is a create operation
     */
    public boolean isCreateOperation() {
        return operation == PinOperation.CREATE;
    }

    /**
     * Checks if this is an update operation
     */
    public boolean isUpdateOperation() {
        return operation == PinOperation.UPDATE;
    }

    /**
     * Checks if this is a validate operation
     */
    public boolean isValidateOperation() {
        return operation == PinOperation.VALIDATE;
    }

    /**
     * Checks if this is a delete operation
     */
    public boolean isDeleteOperation() {
        return operation == PinOperation.DELETE;
    }

    /**
     * Checks if this is an unlock operation
     */
    public boolean isUnlockOperation() {
        return operation == PinOperation.UNLOCK;
    }

    /**
     * Validates the request
     */
    public boolean isValid() {
        return pin != null && !pin.trim().isEmpty() && isValidPinFormat();
    }
}
