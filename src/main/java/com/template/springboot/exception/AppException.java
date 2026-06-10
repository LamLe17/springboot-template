package com.template.springboot.exception;

import lombok.Getter;

/**
 * Base application exception that carries an {@link ErrorCode}.
 *
 * <p>Prefer throwing this or one of its subtypes from service layer code
 * instead of Spring-framework exceptions, to keep business logic decoupled
 * from the HTTP layer.
 */
@Getter
public class AppException extends RuntimeException {

    private final ErrorCode errorCode;

    public AppException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public AppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public AppException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
