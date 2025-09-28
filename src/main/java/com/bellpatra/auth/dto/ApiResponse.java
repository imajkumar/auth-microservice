package com.bellpatra.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standard API Response DTO
 * 
 * Provides consistent response format across all API endpoints
 * Following Netflix microservice standards for response structure
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * Response status - SUCCESS, ERROR, WARNING
     */
    private ResponseStatus status;

    /**
     * HTTP status code
     */
    private Integer statusCode;

    /**
     * Response message
     */
    private String message;

    /**
     * Response data payload
     */
    private T data;

    /**
     * Error details (only present when status is ERROR)
     */
    private ErrorDetails error;

    /**
     * Response metadata
     */
    private ResponseMetadata metadata;

    /**
     * Response timestamp
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Request ID for tracing
     */
    private String requestId;

    /**
     * Response Status Enumeration
     */
    public enum ResponseStatus {
        SUCCESS("Success"),
        ERROR("Error"),
        WARNING("Warning"),
        VALIDATION_ERROR("Validation Error"),
        AUTHENTICATION_ERROR("Authentication Error"),
        AUTHORIZATION_ERROR("Authorization Error"),
        NOT_FOUND("Not Found"),
        CONFLICT("Conflict"),
        INTERNAL_ERROR("Internal Server Error");

        private final String displayName;

        ResponseStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Error Details DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorDetails {
        /**
         * Error code
         */
        private String code;

        /**
         * Error message
         */
        private String message;

        /**
         * Field validation errors
         */
        private List<FieldError> fieldErrors;

        /**
         * Stack trace (only in development)
         */
        private String stackTrace;

        /**
         * Additional error details
         */
        private Object details;
    }

    /**
     * Field Error DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        /**
         * Field name
         */
        private String field;

        /**
         * Rejected value
         */
        private Object rejectedValue;

        /**
         * Error message
         */
        private String message;

        /**
         * Error code
         */
        private String code;
    }

    /**
     * Response Metadata DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ResponseMetadata {
        /**
         * Total number of items (for paginated responses)
         */
        private Long totalItems;

        /**
         * Current page number (for paginated responses)
         */
        private Integer currentPage;

        /**
         * Items per page (for paginated responses)
         */
        private Integer itemsPerPage;

        /**
         * Total number of pages (for paginated responses)
         */
        private Integer totalPages;

        /**
         * Has next page (for paginated responses)
         */
        private Boolean hasNext;

        /**
         * Has previous page (for paginated responses)
         */
        private Boolean hasPrevious;

        /**
         * Processing time in milliseconds
         */
        private Long processingTimeMs;

        /**
         * API version
         */
        private String apiVersion;

        /**
         * Additional metadata
         */
        private Object additional;
    }

    // ===========================================
    // Static Factory Methods
    // ===========================================

    /**
     * Creates a successful response
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.SUCCESS)
                .statusCode(200)
                .message("Operation completed successfully")
                .data(data)
                .build();
    }

    /**
     * Creates a successful response with custom message
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.SUCCESS)
                .statusCode(200)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Creates a successful response with custom message and status code
     */
    public static <T> ApiResponse<T> success(T data, String message, Integer statusCode) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.SUCCESS)
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Creates an error response
     */
    public static <T> ApiResponse<T> error(String message, Integer statusCode) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.ERROR)
                .statusCode(statusCode)
                .message(message)
                .build();
    }

    /**
     * Creates an error response with error details
     */
    public static <T> ApiResponse<T> error(String message, Integer statusCode, ErrorDetails errorDetails) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.ERROR)
                .statusCode(statusCode)
                .message(message)
                .error(errorDetails)
                .build();
    }

    /**
     * Creates a validation error response
     */
    public static <T> ApiResponse<T> validationError(String message, List<FieldError> fieldErrors) {
        ErrorDetails errorDetails = ErrorDetails.builder()
                .fieldErrors(fieldErrors)
                .build();

        return ApiResponse.<T>builder()
                .status(ResponseStatus.VALIDATION_ERROR)
                .statusCode(400)
                .message(message)
                .error(errorDetails)
                .build();
    }

    /**
     * Creates an authentication error response
     */
    public static <T> ApiResponse<T> authenticationError(String message) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.AUTHENTICATION_ERROR)
                .statusCode(401)
                .message(message)
                .build();
    }

    /**
     * Creates an authorization error response
     */
    public static <T> ApiResponse<T> authorizationError(String message) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.AUTHORIZATION_ERROR)
                .statusCode(403)
                .message(message)
                .build();
    }

    /**
     * Creates a not found error response
     */
    public static <T> ApiResponse<T> notFound(String message) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.NOT_FOUND)
                .statusCode(404)
                .message(message)
                .build();
    }

    /**
     * Creates a conflict error response
     */
    public static <T> ApiResponse<T> conflict(String message) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.CONFLICT)
                .statusCode(409)
                .message(message)
                .build();
    }

    /**
     * Creates an internal server error response
     */
    public static <T> ApiResponse<T> internalError(String message) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.INTERNAL_ERROR)
                .statusCode(500)
                .message(message)
                .build();
    }

    /**
     * Creates a warning response
     */
    public static <T> ApiResponse<T> warning(T data, String message) {
        return ApiResponse.<T>builder()
                .status(ResponseStatus.WARNING)
                .statusCode(200)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Creates a paginated response
     */
    public static <T> ApiResponse<List<T>> paginated(List<T> data, Long totalItems, 
                                                     Integer currentPage, Integer itemsPerPage) {
        int totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);
        
        ResponseMetadata metadata = ResponseMetadata.builder()
                .totalItems(totalItems)
                .currentPage(currentPage)
                .itemsPerPage(itemsPerPage)
                .totalPages(totalPages)
                .hasNext(currentPage < totalPages)
                .hasPrevious(currentPage > 1)
                .build();

        return ApiResponse.<List<T>>builder()
                .status(ResponseStatus.SUCCESS)
                .statusCode(200)
                .message("Data retrieved successfully")
                .data(data)
                .metadata(metadata)
                .build();
    }
}
