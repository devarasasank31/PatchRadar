package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.RiskFindingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

/** Repository for RiskFindingEntity. */
public interface RiskFindingEntityRepository extends JpaRepository<RiskFindingEntity, UUID> {

    List<RiskFindingEntity> findByAnalysisId(UUID analysisId);

    long countByAnalysisId(UUID analysisId);
}