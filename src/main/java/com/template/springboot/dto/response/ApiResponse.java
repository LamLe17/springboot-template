package com.template.springboot.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.Instant;

/**
 * Standard API response envelope.
 *
 * <p>Every HTTP response body is wrapped in this structure so that clients
 * always receive a consistent shape, regardless of success or failure.
 *
 * @param <T> the type of the {@code data} payload (use {@code Void} for no data)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    @Builder.Default
    private boolean success = true;

    private int code;
    private String message;
    private T data;

    @Builder.Default
    private Instant timestamp = Instant.now();

    // ── Static factory methods ────────────────────────────────────────────────

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .code(200)
                .message("Success")
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .code(200)
                .message(message)
                .data(data)
                .build();
    }

    public static ApiResponse<Void> successNoData(String message) {
        return ApiResponse.<Void>builder()
                .success(true)
                .code(200)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .code(code)
                .message(message)
                .build();
    }
}
