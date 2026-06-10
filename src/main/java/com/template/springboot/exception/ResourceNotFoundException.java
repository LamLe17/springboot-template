package com.template.springboot.exception;

/**
 * Thrown when a requested resource cannot be found.
 * Maps to HTTP {@code 404 Not Found}.
 *
 * <p>Use the appropriate {@link ErrorCode} for the resource type, e.g.
 * {@code ErrorCode.PRODUCT_NOT_FOUND} for products.
 */
public class ResourceNotFoundException extends AppException {

    public ResourceNotFoundException(ErrorCode errorCode, String resourceName, String field, Object value) {
        super(errorCode,
              String.format("%s not found with %s: '%s'", resourceName, field, value));
    }

    public ResourceNotFoundException(ErrorCode errorCode, String resourceName, Long id) {
        super(errorCode,
              String.format("%s not found with id: %d", resourceName, id));
    }
}
