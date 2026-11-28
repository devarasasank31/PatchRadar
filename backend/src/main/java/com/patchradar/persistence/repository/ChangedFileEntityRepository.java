package com.patchradar.persistence.repository;

import com.patchradar.common.enums.FileChangeStatus;
import com.patchradar.persistence.entity.ChangedFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

/** Repository for ChangedFileEntity. */
public interface ChangedFileEntityRepository extends JpaRepository<ChangedFileEntity, UUID> {

    List<ChangedFileEntity> findByAnalysisId(UUID analysisId);

    List<ChangedFileEntity> findByChangeStatus(FileChangeStatus status);
}