package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.TestRecommendationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

/** Repository for TestRecommendationEntity. */
public interface TestRecommendationEntityRepository extends JpaRepository<TestRecommendationEntity, UUID> {

    List<TestRecommendationEntity> findByAnalysisId(UUID analysisId);

    long countByAnalysisId(UUID analysisId);
}