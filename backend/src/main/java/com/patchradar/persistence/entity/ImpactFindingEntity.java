package com.patchradar.persistence.entity;

import com.patchradar.common.enums.ConfidenceLevel;
import com.patchradar.common.enums.ImpactRelation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One "this file may affect that component" conclusion, always traceable to a
 * dependency path inside the repository.
 */
@Entity
@Table(name = "impact_findings")
@Getter
@Setter
@NoArgsConstructor
public class ImpactFindingEntity extends BaseEntity {

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    @Column(name = "changed_path", nullable = false, length = 1000)
    private String changedPath;

    @Column(name = "affected_path", nullable = false, length = 1000)
    private String affectedPath;

    @Column(name = "affected_component", length = 64)
    private String affectedComponent;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation", nullable = false, length = 16)
    private ImpactRelation relation;

    @Column(name = "depth", nullable = false)
    private int depth;

    @Enumerated(EnumType.STRING)
    @Column(name = "confidence", nullable = false, length = 16)
    private ConfidenceLevel confidence;

    @Column(name = "reason", length = 1000)
    private String reason;

    /** Human readable dependency path, for example {@code A.java -> B.java -> C.java}. */
    @Column(name = "dependency_path", length = 4000)
    private String dependencyPath;
}