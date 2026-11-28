package com.patchradar.common.enums;

/**
 * Risk classification derived deterministically from the 0-100 score.
 */
public enum RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    /** Score boundaries are inclusive at the lower bound: 0-24, 25-49, 50-74, 75-100. */
    public static RiskLevel fromScore(int score) {
        if (score < 25) {
            return LOW;
        }
        if (score < 50) {
            return MEDIUM;
        }
        if (score < 75) {
            return HIGH;
        }
        return CRITICAL;
    }
}
