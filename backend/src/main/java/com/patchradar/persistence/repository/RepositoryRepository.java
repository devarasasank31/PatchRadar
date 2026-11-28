package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.RepositoryEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryRepository extends JpaRepository<RepositoryEntity, UUID> {

    Optional<RepositoryEntity> findByOwnerAndName(String owner, String name);

    Optional<RepositoryEntity> findByFullNameIgnoreCase(String fullName);
}
