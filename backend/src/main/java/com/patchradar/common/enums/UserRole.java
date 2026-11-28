package com.patchradar.common.enums;

/** Role of a local API identity stored in the {@code users} table. */
public enum UserRole {
    API_CLIENT("api_client"),
    ADMIN("admin"),
    SERVICE("service");

    private final String dbValue;

    UserRole(String dbValue) {
        this.dbValue = dbValue;
    }

    /** Value persisted in the database (matches the CHECK constraint). */
    public String dbValue() {
        return dbValue;
    }
}
