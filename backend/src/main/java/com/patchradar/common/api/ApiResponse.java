package com.patchradar.common.api;

import java.time.Instant;

/**
 * Uniform envelope returned by every PatchRadar REST endpoint.
 *
 * <p>Keeping a single response shape lets the frontend handle success and
 * failure paths consistently and makes the OpenAPI contract predictable.</p>
 *
 * @param success whether the request completed successfully
 * @param data    the payload, {@code null} for failures
 * @param error   error details, {@code null} for successes
 * @param timestamp moment the response was produced
 */
public record ApiResponse<T>(boolean success,
                             T data,
                             ApiError error,
                             Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> failure(ApiError error) {
        return new ApiResponse<>(false, null, error, Instant.now());
    }
}
