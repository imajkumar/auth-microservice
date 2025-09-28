package com.bellpatra.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * User Exception
 * 
 * Custom exception for user-related errors
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
public class UserException extends RuntimeException {
    
    private final HttpStatus httpStatus;
    private final String errorCode;

    public UserException(String message) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "USER_ERROR";
    }

    public UserException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = "USER_ERROR";
    }

    public UserException(String message, String errorCode) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = errorCode;
    }

    public UserException(String message, HttpStatus httpStatus, String errorCode) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public UserException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "USER_ERROR";
    }

    public UserException(String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = "USER_ERROR";
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
