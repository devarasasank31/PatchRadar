package com.patchradar.exception;

import org.springframework.http.HttpStatus;

/**
 * Stable machine readable error codes returned by the API.
 *
 * <p>Codes never change once released: clients may branch on them. The HTTP
 * status is carried alongside so logs and responses stay consistent.</p>
 */
public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "One or more request fields are invalid"),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "The request body could not be parsed"),
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "A request parameter is invalid"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "The requested resource does not exist"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "The HTTP method is not supported for this resource"),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The content type is not supported"),
    CONFLICT(HttpStatus.CONFLICT, "The request conflicts with the current state"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Authentication is required for this endpoint"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "The upstream rate limit has been exceeded"),
    UPSTREAM_ERROR(HttpStatus.BAD_GATEWAY, "The upstream service returned an error"),
    UPSTREAM_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "The upstream service did not respond in time"),
    ANALYSIS_FAILED(HttpStatus.UNPROCESSABLE_ENTITY, "The analysis could not be completed"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus status() {
        return status;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
