package com.patchradar.exception;

/** Raised when an upstream service fails or times out (502 / 504). */
public class UpstreamServiceException extends PatchRadarException {

    private final String service;

    public UpstreamServiceException(String service, String message) {
        super(ErrorCode.UPSTREAM_ERROR, message);
        this.service = service;
    }

    public UpstreamServiceException(String service, String message, ErrorCode code) {
        super(code, message);
        this.service = service;
    }

    public UpstreamServiceException(String service, String message, Throwable cause) {
        super(ErrorCode.UPSTREAM_ERROR, message, cause);
        this.service = service;
    }

    /** Name of the upstream system, for example {@code github}. */
    public String service() {
        return service;
    }
}
