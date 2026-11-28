package com.patchradar.persistence.entity;

import com.patchradar.common.enums.ConfidenceLevel;
import com.patchradar.common.enums.DependencyRelationship;
import com.patchradar.common.enums.TargetScope;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A single edge of the dependency graph built for one analysis. */
@Entity
@Table(name = "dependencies")
@Getter
@Setter
@NoArgsConstructor
public class DependencyEntity {

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    @Column(name = "source_path", nullable = false, length = 1000)
    private String sourcePath;

    @Column(name = "source_symbol", length = 600)
    private String sourceSymbol;

    @Column(name = "target_path", nullable = false, length = 1000)
    private String targetPath;

    @Column(name = "target_symbol", length = 600)
    private String targetSymbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "relationship", nullable = false, length = 32)
    private DependencyRelationship relationship;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_scope", nullable = false, length = 16)
    private TargetScope targetScope = TargetScope.INTERNAL;

    @Column(name = "line")
    private Integer line;

    @Enumerated(EnumType.STRING)
    @Column(name = "confidence", nullable = false, length = 16)
    private ConfidenceLevel confidence = ConfidenceLevel.HIGH;
}