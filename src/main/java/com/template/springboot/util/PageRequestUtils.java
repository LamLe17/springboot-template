package com.template.springboot.util;

import com.template.springboot.exception.AppException;
import com.template.springboot.exception.ErrorCode;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Utility for building validated {@link Pageable} instances from controller
 * request parameters.
 *
 * <p>Providing a {@code sortBy} allowlist prevents SQL-injection-style
 * attacks where a caller could pass {@code sortBy=password} and expose
 * sensitive data ordering.
 */
public final class PageRequestUtils {

    private static final int MAX_PAGE_SIZE = 100;

    private PageRequestUtils() { /* utility class */ }

    /**
     * Builds a {@link Pageable} and validates that the requested sort field is
     * in the provided allowlist.
     *
     * @param page      zero-based page index
     * @param size      page size (capped at {@value MAX_PAGE_SIZE})
     * @param sortBy    field name to sort by (must be in {@code allowedSortFields})
     * @param sortDir   {@code "asc"} or {@code "desc"} (case-insensitive)
     * @param allowedSortFields whitelist of safe field names
     * @throws AppException when {@code sortBy} is not in the allowlist
     */
    public static Pageable of(int page, int size, String sortBy, String sortDir,
                              Set<String> allowedSortFields) {
        if (!allowedSortFields.contains(sortBy)) {
            throw new AppException(ErrorCode.INVALID_REQUEST,
                    "Sorting by '" + sortBy + "' is not allowed. Allowed fields: " + allowedSortFields);
        }

        int clampedSize = Math.clamp(size, 1, MAX_PAGE_SIZE);
        int clampedPage = Math.max(page, 0);

        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return PageRequest.of(clampedPage, clampedSize, sort);
    }

    /**
     * Simplified overload without sort field validation (use only for
     * internal / trusted callers).
     */
    public static Pageable of(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE)
        );
    }
}
