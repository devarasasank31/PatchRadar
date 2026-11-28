package com.patchradar.exception;

/** Raised when GitHub (or another upstream) returns 429 / secondary limits. */
public class RateLimitExceededException extends PatchRadarException {

    private final long resetEpochSeconds;

    public RateLimitExceededException(String message, long resetEpochSeconds) {
        super(ErrorCode.RATE_LIMITED, message);
        this.resetEpochSeconds = resetEpochSeconds;
    }

    /** Epoch seconds at which the upstream quota resets, 0 when unknown. */
    public long resetEpochSeconds() {
        return resetEpochSeconds;
    }
}
