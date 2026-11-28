package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.DependencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

/** Repository for DependencyEntity. */
public interface DependencyEntityRepository extends JpaRepository<DependencyEntity, UUID> {

    List<DependencyEntity> findByAnalysisId(UUID analysisId);

    long countByAnalysisId(UUID analysisId);
}