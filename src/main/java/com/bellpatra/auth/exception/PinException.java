package com.bellpatra.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * PIN Exception
 * 
 * Custom exception for PIN-related errors
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
public class PinException extends RuntimeException {
    
    private final HttpStatus httpStatus;
    private final String errorCode;

    public PinException(String message) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "PIN_ERROR";
    }

    public PinException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = "PIN_ERROR";
    }

    public PinException(String message, String errorCode) {
        super(message);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = errorCode;
    }

    public PinException(String message, HttpStatus httpStatus, String errorCode) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public PinException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = HttpStatus.BAD_REQUEST;
        this.errorCode = "PIN_ERROR";
    }

    public PinException(String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = "PIN_ERROR";
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
