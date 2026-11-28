package com.patchradar.exception;

/** Raised when a request races with another write (409). */
public class ConflictException extends PatchRadarException {

    public ConflictException(String message) {
        super(ErrorCode.CONFLICT, message);
    }
}
