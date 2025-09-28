package com.bellpatra.auth.exception;

import com.bellpatra.auth.dto.ApiResponse;
import org.springframework.http.HttpStatus;

import java.util.List;

/**
 * Validation Exception
 * 
 * Custom exception for validation errors
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
public class ValidationException extends RuntimeException {
    
    private final HttpStatus httpStatus;
    private final String errorCode;
    private final List<ApiResponse.FieldError> fieldErrors;

    public ValidationException(String message) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "VALIDATION_ERROR";
        this.fieldErrors = List.of();
    }

    public ValidationException(String message, List<ApiResponse.FieldError> fieldErrors) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "VALIDATION_ERROR";
        this.fieldErrors = fieldErrors;
    }

    public ValidationException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = "VALIDATION_ERROR";
        this.fieldErrors = List.of();
    }

    public ValidationException(String message, HttpStatus httpStatus, List<ApiResponse.FieldError> fieldErrors) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = "VALIDATION_ERROR";
        this.fieldErrors = fieldErrors;
    }

    public ValidationException(String message, String errorCode) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = errorCode;
        this.fieldErrors = List.of();
    }

    public ValidationException(String message, String errorCode, List<ApiResponse.FieldError> fieldErrors) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = errorCode;
        this.fieldErrors = fieldErrors;
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "VALIDATION_ERROR";
        this.fieldErrors = List.of();
    }

    public ValidationException(String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = "VALIDATION_ERROR";
        this.fieldErrors = List.of();
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public List<ApiResponse.FieldError> getFieldErrors() {
        return fieldErrors;
    }
}
