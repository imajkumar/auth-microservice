package com.bellpatra.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * Authentication Service Exception
 * 
 * Custom exception for authentication service errors
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
public class AuthenticationServiceException extends RuntimeException {
    
    private final HttpStatus httpStatus;
    private final String errorCode;

    public AuthenticationServiceException(String message) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "AUTH_ERROR";
    }

    public AuthenticationServiceException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = "AUTH_ERROR";
    }

    public AuthenticationServiceException(String message, String errorCode) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = errorCode;
    }

    public AuthenticationServiceException(String message, HttpStatus httpStatus, String errorCode) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public AuthenticationServiceException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "AUTH_ERROR";
    }

    public AuthenticationServiceException(String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = "AUTH_ERROR";
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
