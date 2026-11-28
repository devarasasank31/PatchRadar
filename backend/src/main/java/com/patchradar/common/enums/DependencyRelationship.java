package com.patchradar.common.enums;

/** Relationship type of an edge in the dependency graph. */
public enum DependencyRelationship {
    /** A file or symbol imports another type. */
    IMPORTS,
    /** A type extends another type. */
    EXTENDS,
    /** A type implements an interface. */
    IMPLEMENTS,
    /** A type is injected into another type (constructor/field injection). */
    INJECTS,
    /** A method calls another method of a different type. */
    CALLS,
    /** The symbol exposes an HTTP endpoint. */
    DEFINES_ENDPOINT,
    /** Any other reference (type usage, annotation, constant). */
    REFERENCES,
    /** A test targets the given production type. */
    TESTS
}
