package com.patchradar.persistence.entity;

import com.patchradar.common.enums.TestPriority;
import com.patchradar.common.enums.TestType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A recommended test together with the evidence that motivated it. */
@Entity
@Table(name = "test_recommendations")
@Getter
@Setter
@NoArgsConstructor
public class TestRecommendationEntity extends BaseEntity {

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    @Column(name = "test_name", nullable = false, length = 300)
    private String testName;

    @Enumerated(EnumType.STRING)
    @Column(name = "test_type", nullable = false, length = 32)
    private TestType testType;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 16)
    private TestPriority priority;

    @Column(name = "rationale", nullable = false, length = 4000)
    private String rationale;

    @Column(name = "related_path", length = 1000)
    private String relatedPath;

    @Column(name = "related_symbol", length = 600)
    private String relatedSymbol;

    @Column(name = "existing_test_path", length = 1000)
    private String existingTestPath;

    @Column(name = "existing_test_found", nullable = false)
    private boolean existingTestFound;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;
}