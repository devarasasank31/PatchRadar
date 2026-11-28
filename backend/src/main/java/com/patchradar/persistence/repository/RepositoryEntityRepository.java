package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.RepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.Optional;

/** Repository for RepositoryEntity. */
public interface RepositoryEntityRepository extends JpaRepository<RepositoryEntity, UUID> {

    Optional<RepositoryEntity> findByFullName(String fullName);

    Optional<RepositoryEntity> findByOwnerAndName(String owner, String name);
}