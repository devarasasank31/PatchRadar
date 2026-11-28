package com.patchradar.persistence.entity;

import com.patchradar.common.enums.AnalysisStatus;
import com.patchradar.common.enums.ConfidenceLevel;
import com.patchradar.common.enums.RiskLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The persisted result of one pull request analysis. All detail rows
 * (changed files, symbols, dependencies, findings) reference this row and are
 * removed with it.
 */
@Entity
@Table(name = "analyses")
@Getter
@Setter
@NoArgsConstructor
public class AnalysisEntity {

    @Column(name = "repository_id")
    private UUID repositoryId;

    @Column(name = "pull_request_id")
    private UUID pullRequestId;

    @Column(name = "repository_full_name", nullable = false, length = 320)
    private String repositoryFullName;

    @Column(name = "pull_request_number", nullable = false)
    private Integer pullRequestNumber;

    @Column(name = "pull_request_title", length = 500)
    private String pullRequestTitle;

    @Column(name = "pull_request_author", length = 100)
    private String pullRequestAuthor;

    @Column(name = "pull_request_url", length = 500)
    private String pullRequestUrl;

    @Column(name = "base_ref", length = 255)
    private String baseRef;

    @Column(name = "head_ref", length = 255)
    private String headRef;

    @Column(name = "base_sha", length = 64)
    private String baseSha;

    @Column(name = "head_sha", length = 64)
    private String headSha;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private AnalysisStatus status = AnalysisStatus.PENDING;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", length = 16)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "confidence", length = 16)
    private ConfidenceLevel confidence;

    @Column(name = "changed_files_count", nullable = false)
    private int changedFilesCount;

    @Column(name = "added_lines", nullable = false)
    private int addedLines;

    @Column(name = "deleted_lines", nullable = false)
    private int deletedLines;

    @Column(name = "patch_available", nullable = false)
    private boolean patchAvailable;

    /** FULL (all sources parsed), PARTIAL (subset) or UNAVAILABLE (diff only). */
    @Column(name = "source_mode", length = 32)
    private String sourceMode;

    @Column(name = "ai_summary", length = 4000)
    private String aiSummary;

    @Column(name = "ai_status", length = 32)
    private String aiStatus;

    @Column(name = "error_code", length = 64)
    private String errorCode;

    @Column(name = "error_message", length = 4000)
    private String errorMessage;

    @Column(name = "analysis_duration_ms")
    private Long analysisDurationMs;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;
}