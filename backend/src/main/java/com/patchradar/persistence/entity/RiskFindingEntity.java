package com.patchradar.persistence.entity;

import com.patchradar.common.enums.RiskLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One weighted contribution to the overall risk score. Every finding carries
 * its score, weight, explanation and evidence so the total is reproducible.
 */
@Entity
@Table(name = "risk_findings")
@Getter
@Setter
@NoArgsConstructor
public class RiskFindingEntity extends BaseEntity {

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    /** Stable factor identifier, for example {@code API_CONTRACT_CHANGE}. */
    @Column(name = "factor_key", nullable = false, length = 64)
    private String factorKey;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "score_contribution", nullable = false)
    private int scoreContribution;

    @Column(name = "weight", nullable = false, precision = 6, scale = 2)
    private BigDecimal weight;

    @Enumerated(EnumType.STRING)
    @Column(name = "level", nullable = false, length = 16)
    private RiskLevel level;

    @Column(name = "explanation", length = 4000)
    private String explanation;

    /** JSON array of evidence entries (file paths, line numbers, symbols). */
    @Column(name = "evidence", length = 4000)
    private String evidence;
}