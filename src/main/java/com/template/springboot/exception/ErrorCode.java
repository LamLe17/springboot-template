package com.template.springboot.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // Auth errors (1000-1099)
    INVALID_CREDENTIALS(1001, "Invalid username or password", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(1002, "Token has expired", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(1003, "Token is invalid", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID(1004, "Refresh token is invalid or revoked", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1005, "Unauthorized access", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(1006, "Access denied", HttpStatus.FORBIDDEN),

    // User errors (1100-1199)
    USER_NOT_FOUND(1100, "User not found", HttpStatus.NOT_FOUND),
    USERNAME_ALREADY_EXISTS(1101, "Username already exists", HttpStatus.CONFLICT),
    EMAIL_ALREADY_EXISTS(1102, "Email already exists", HttpStatus.CONFLICT),
    USER_DISABLED(1103, "User account is disabled", HttpStatus.FORBIDDEN),

    // Product errors (1200-1299)
    PRODUCT_NOT_FOUND(1200, "Product not found", HttpStatus.NOT_FOUND),

    // Validation errors (1400-1499)
    VALIDATION_FAILED(1400, "Validation failed", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST(1401, "Invalid request", HttpStatus.BAD_REQUEST),

    // Server errors (5000-5099)
    INTERNAL_SERVER_ERROR(5000, "An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
