package com.patchradar.common.enums;

/** Where a dependency target lives. */
public enum TargetScope {
    /** Resolved to a file inside the analysed repository. */
    INTERNAL,
    /** External library or JDK type with no file in this repository. */
    EXTERNAL,
    /** Could not be resolved. */
    UNKNOWN
}
