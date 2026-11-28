package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.CodeSymbolEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

/** Repository for CodeSymbolEntity. */
public interface CodeSymbolEntityRepository extends JpaRepository<CodeSymbolEntity, UUID> {

    List<CodeSymbolEntity> findByAnalysisId(UUID analysisId);

    List<CodeSymbolEntity> findByFilePath(String filePath);
}