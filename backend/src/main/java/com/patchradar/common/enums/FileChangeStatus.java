package com.patchradar.common.enums;

/** GitHub pull request file change status, stored and returned in upper case. */
public enum FileChangeStatus {
    ADDED,
    MODIFIED,
    REMOVED,
    RENAMED,
    COPIED,
    CHANGED;

    /** Maps the GitHub API status string onto the internal enum. */
    public static FileChangeStatus fromApiValue(String value) {
        if (value == null) {
            return CHANGED;
        }
        return switch (value.toLowerCase()) {
            case "added" -> ADDED;
            case "modified" -> MODIFIED;
            case "removed" -> REMOVED;
            case "renamed" -> RENAMED;
            case "copied" -> COPIED;
            default -> CHANGED;
        };
    }
}
