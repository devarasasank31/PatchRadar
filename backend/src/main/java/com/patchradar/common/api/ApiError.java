package com.patchradar.common.api;

import java.time.Instant;
import java.util.List;

/**
 * Structured error payload returned inside {@link ApiResponse#failure(ApiError)}.
 *
 * @param code    stable machine readable error code (for example {@code VALIDATION_ERROR})
 * @param message human readable summary
 * @param fieldErrors per field validation messages, empty when not applicable
 */
public record ApiError(String code,
                       String message,
                       List<FieldError> fieldErrors,
                       Instant timestamp) {

    public record FieldError(String field, String message) {
    }

    public static ApiError of(String code, String message) {
        return new ApiError(code, message, List.of(), Instant.now());
    }

    public static ApiError of(String code, String message, List<FieldError> fieldErrors) {
        return new ApiError(code, message, fieldErrors, Instant.now());
    }
}
