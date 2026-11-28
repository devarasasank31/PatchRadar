package com.patchradar.persistence.repository;

import com.patchradar.common.enums.AnalysisStatus;
import com.patchradar.persistence.entity.AnalysisEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repository for Analysis entities. */
public interface AnalysisRepository extends JpaRepository<AnalysisEntity, UUID> {

    Page<AnalysisEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<AnalysisEntity> findTop10ByOrderByCreatedAtDesc();

    List<AnalysisEntity> findByRepositoryFullNameIgnoreCaseOrderByCreatedAtDesc(String repositoryFullName);

    List<AnalysisEntity> findByStatus(AnalysisStatus status);

    /** Aggregates used by the dashboard: count, average score and risk histogram. */
    @Query("""
            SELECT COUNT(a),
                   COALESCE(AVG(a.riskScore), 0),
                   COALESCE(SUM(CASE WHEN a.riskLevel = 'CRITICAL' OR a.riskLevel = 'HIGH' THEN 1 ELSE 0 END), 0)
            FROM AnalysisEntity a
            WHERE a.status = ?1
            """)
    Object[] summarizeAnalysisStatus(AnalysisStatus status);

    @Query("""
            SELECT a.riskLevel, COUNT(a)
            FROM AnalysisEntity a
            WHERE a.status = ?1
            GROUP BY a.riskLevel
            """)
    List<Object[]> riskDistribution(AnalysisStatus status);
}