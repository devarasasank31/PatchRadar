package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.ImpactFindingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

/** Repository for ImpactFindingEntity. */
public interface ImpactFindingEntityRepository extends JpaRepository<ImpactFindingEntity, UUID> {

    List<ImpactFindingEntity> findByAnalysisId(UUID analysisId);

    long countByAnalysisId(UUID analysisId);
}