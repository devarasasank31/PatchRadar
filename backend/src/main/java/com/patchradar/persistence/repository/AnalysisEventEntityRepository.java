package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.AnalysisEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

/** Repository for AnalysisEventEntity. */
public interface AnalysisEventEntityRepository extends JpaRepository<AnalysisEventEntity, UUID> {

    List<AnalysisEventEntity> findByAnalysisId(UUID analysisId);

    long countByAnalysisId(UUID analysisId);
}