package com.patchradar.persistence.entity;

import com.patchradar.common.enums.EventLevel;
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
 * Progress/event log of an analysis run. Used to render the analysis timeline
 * and to diagnose failures.
 */
@Entity
@Table(name = "analysis_events")
@Getter
@Setter
@NoArgsConstructor
public class AnalysisEventEntity extends BaseEntity {

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    @Column(name = "stage", nullable = false, length = 64)
    private String stage;

    @Enumerated(EnumType.STRING)
    @Column(name = "level", nullable = false, length = 16)
    private EventLevel level = EventLevel.INFO;

    @Column(name = "message", nullable = false, length = 4000)
    private String message;

    @Column(name = "details", length = 4000)
    private String details;
}