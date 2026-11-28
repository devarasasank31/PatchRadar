package com.patchradar.exception;

/**
 * Base type for every business failure that must be surfaced to API clients
 * with a defined status code and stable error code.
 */
public abstract class PatchRadarException extends RuntimeException {

    private final ErrorCode errorCode;

    protected PatchRadarException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected PatchRadarException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
