package com.template.springboot.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Centralised error codes used throughout the application.
 *
 * <p>Naming convention: {@code DOMAIN_DESCRIPTION} (e.g. {@code USER_NOT_FOUND}).
 * Each code carries:
 * <ul>
 *   <li>a numeric business code returned in the API response body;</li>
 *   <li>a human-readable default message;</li>
 *   <li>the HTTP status to respond with.</li>
 * </ul>
 */
@Getter
public enum ErrorCode {

    // ── Authentication / Token (1000–1099) ────────────────────────────────────
    INVALID_CREDENTIALS    (1001, "Invalid username or password",             HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED          (1002, "Token has expired",                        HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID          (1003, "Token is invalid",                         HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID  (1004, "Refresh token is invalid or revoked",      HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED           (1005, "Authentication required",                  HttpStatus.UNAUTHORIZED),
    FORBIDDEN              (1006, "You do not have permission for this action",HttpStatus.FORBIDDEN),

    // ── User (1100–1199) ──────────────────────────────────────────────────────
    USER_NOT_FOUND         (1100, "User not found",                           HttpStatus.NOT_FOUND),
    USERNAME_ALREADY_EXISTS(1101, "Username is already taken",                HttpStatus.CONFLICT),
    EMAIL_ALREADY_EXISTS   (1102, "Email address is already registered",      HttpStatus.CONFLICT),
    USER_DISABLED          (1103, "User account is disabled",                 HttpStatus.FORBIDDEN),

    // ── Product (1200–1299) ───────────────────────────────────────────────────
    PRODUCT_NOT_FOUND      (1200, "Product not found",                        HttpStatus.NOT_FOUND),

    // ── Validation / Request (1400–1499) ─────────────────────────────────────
    VALIDATION_FAILED      (1400, "Request validation failed",                HttpStatus.BAD_REQUEST),
    INVALID_REQUEST        (1401, "Invalid request",                          HttpStatus.BAD_REQUEST),

    // ── Server (5000–5099) ────────────────────────────────────────────────────
    INTERNAL_SERVER_ERROR  (5000, "An unexpected error occurred",             HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
