package com.patchradar.common.enums;

/** Coarse classification of a changed file used for scoring and filtering. */
public enum FileCategory {
    SOURCE,
    TEST,
    CONFIG,
    MIGRATION,
    BUILD,
    DOCS,
    ASSET,
    OTHER
}
