package com.patchradar.exception;

/** Raised when the caller supplied semantically invalid input (400). */
public class BadRequestException extends PatchRadarException {

    public BadRequestException(String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
    }
}
