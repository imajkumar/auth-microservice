package com.bellpatra.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * Token Exception
 * 
 * Custom exception for token-related errors
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
public class TokenException extends RuntimeException {
    
    private final HttpStatus httpStatus;
    private final String errorCode;

    public TokenException(String message) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "TOKEN_ERROR";
    }

    public TokenException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = "TOKEN_ERROR";
    }

    public TokenException(String message, String errorCode) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = errorCode;
    }

    public TokenException(String message, HttpStatus httpStatus, String errorCode) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public TokenException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "TOKEN_ERROR";
    }

    public TokenException(String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = "TOKEN_ERROR";
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
