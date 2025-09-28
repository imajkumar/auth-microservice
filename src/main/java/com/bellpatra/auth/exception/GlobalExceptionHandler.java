package com.bellpatra.auth.exception;

import com.bellpatra.auth.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Global Exception Handler
 * 
 * Handles all exceptions thrown by the application
 * Provides consistent error responses
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationErrors(MethodArgumentNotValidException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        
        List<ApiResponse.FieldError> fieldErrors = new ArrayList<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError) {
                FieldError fieldError = (FieldError) error;
                fieldErrors.add(ApiResponse.FieldError.builder()
                        .field(fieldError.getField())
                        .rejectedValue(fieldError.getRejectedValue())
                        .message(fieldError.getDefaultMessage())
                        .code(fieldError.getCode())
                        .build());
            }
        });

        return ResponseEntity.badRequest().body(
                ApiResponse.validationError("Validation failed", fieldErrors)
        );
    }

    /**
     * Handles authentication exceptions
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(AuthenticationException ex) {
        log.warn("Authentication error: {}", ex.getMessage());
        
        String message = "Authentication failed";
        if (ex instanceof BadCredentialsException) {
            message = "Invalid credentials";
        } else if (ex instanceof DisabledException) {
            message = "Account is disabled";
        } else if (ex instanceof LockedException) {
            message = "Account is locked";
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiResponse.authenticationError(message)
        );
    }

    /**
     * Handles access denied exceptions
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                ApiResponse.authorizationError("Access denied")
        );
    }

    /**
     * Handles custom authentication exceptions
     */
    @ExceptionHandler(AuthenticationServiceException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationServiceException(AuthenticationServiceException ex) {
        log.warn("Authentication service error: {}", ex.getMessage());
        
        return ResponseEntity.status(ex.getHttpStatus()).body(
                ApiResponse.error(ex.getMessage(), ex.getHttpStatus().value())
        );
    }

    /**
     * Handles custom user exceptions
     */
    @ExceptionHandler(UserException.class)
    public ResponseEntity<ApiResponse<Void>> handleUserException(UserException ex) {
        log.warn("User error: {}", ex.getMessage());
        
        return ResponseEntity.status(ex.getHttpStatus()).body(
                ApiResponse.error(ex.getMessage(), ex.getHttpStatus().value())
        );
    }

    /**
     * Handles custom PIN exceptions
     */
    @ExceptionHandler(PinException.class)
    public ResponseEntity<ApiResponse<Void>> handlePinException(PinException ex) {
        log.warn("PIN error: {}", ex.getMessage());
        
        return ResponseEntity.status(ex.getHttpStatus()).body(
                ApiResponse.error(ex.getMessage(), ex.getHttpStatus().value())
        );
    }

    /**
     * Handles custom token exceptions
     */
    @ExceptionHandler(TokenException.class)
    public ResponseEntity<ApiResponse<Void>> handleTokenException(TokenException ex) {
        log.warn("Token error: {}", ex.getMessage());
        
        return ResponseEntity.status(ex.getHttpStatus()).body(
                ApiResponse.error(ex.getMessage(), ex.getHttpStatus().value())
        );
    }

    /**
     * Handles custom validation exceptions
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(ValidationException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        
        return ResponseEntity.badRequest().body(
                ApiResponse.validationError(ex.getMessage(), ex.getFieldErrors())
        );
    }

    /**
     * Handles custom business logic exceptions
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        log.warn("Business error: {}", ex.getMessage());
        
        return ResponseEntity.status(ex.getHttpStatus()).body(
                ApiResponse.error(ex.getMessage(), ex.getHttpStatus().value())
        );
    }

    /**
     * Handles illegal argument exceptions
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Illegal argument error: {}", ex.getMessage());
        
        return ResponseEntity.badRequest().body(
                ApiResponse.error("Invalid argument: " + ex.getMessage(), HttpStatus.BAD_REQUEST.value())
        );
    }

    /**
     * Handles illegal state exceptions
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalStateException(IllegalStateException ex) {
        log.warn("Illegal state error: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                ApiResponse.error("Invalid state: " + ex.getMessage(), HttpStatus.CONFLICT.value())
        );
    }

    /**
     * Handles runtime exceptions
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime error: {}", ex.getMessage(), ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.internalError("An unexpected error occurred")
        );
    }

    /**
     * Handles all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex, WebRequest request) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.internalError("An unexpected error occurred")
        );
    }
}
