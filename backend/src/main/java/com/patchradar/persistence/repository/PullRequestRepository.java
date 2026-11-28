package com.patchradar.persistence.repository;

import com.patchradar.persistence.entity.PullRequestEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PullRequestRepository extends JpaRepository<PullRequestEntity, UUID> {

    Optional<PullRequestEntity> findByRepositoryIdAndNumber(UUID repositoryId, Integer number);
}
