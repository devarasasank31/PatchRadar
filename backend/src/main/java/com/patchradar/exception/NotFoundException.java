package com.patchradar.exception;

/** Raised when a requested entity does not exist (404). */
public class NotFoundException extends PatchRadarException {

    public NotFoundException(String message) {
        super(ErrorCode.RESOURCE_NOT_FOUND, message);
    }

    public static NotFoundException of(String resource, Object id) {
        return new NotFoundException(resource + " '" + id + "' was not found");
    }
}
