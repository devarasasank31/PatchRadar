package com.patchradar.persistence.entity;

import com.patchradar.common.enums.FileCategory;
import com.patchradar.common.enums.FileChangeStatus;
import com.patchradar.common.enums.RiskLevel;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One file touched by the pull request, with its diff statistics. */
@Entity
@Table(name = "changed_files")
@Getter
@Setter
@NoArgsConstructor
public class ChangedFileEntity {

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    @Column(name = "path", nullable = false, length = 1000)
    private String path;

    @Column(name = "previous_path", length = 1000)
    private String previousPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_status", nullable = false, length = 16)
    private FileChangeStatus changeStatus;

    @Column(name = "additions", nullable = false)
    private int additions;

    @Column(name = "deletions", nullable = false)
    private int deletions;

    @Column(name = "changes", nullable = false)
    private int changes;

    /** Unified diff snippet, truncated by the application before storage. */
    @Column(name = "patch", length = 20000)
    private String patch;

    @Column(name = "patch_truncated", nullable = false)
    private boolean patchTruncated;

    @Column(name = "language", length = 64)
    private String language;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 32)
    private FileCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", length = 16)
    private RiskLevel riskLevel;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(name = "is_binary", nullable = false)
    private boolean binary;
}