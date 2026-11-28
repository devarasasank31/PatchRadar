package com.patchradar.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A GitHub repository that has been analysed at least once. */
@Entity
@Table(name = "repositories", indexes = {
    @jakarta.persistence.Index(name = "idx_repositories_full_name", columnList = "full_name"),
    @jakarta.persistence.Index(name = "idx_repositories_last_analysed", columnList = "last_analysed_at")
})
@Getter
@Setter
@NoArgsConstructor
public class RepositoryEntity extends BaseEntity {

    @Column(name = "provider", nullable = false, length = 16)
    private String provider = "github";

    @Column(name = "owner", nullable = false, length = 100)
    private String owner;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "full_name", nullable = false, length = 320, unique = true)
    private String fullName;

    @Column(name = "html_url", nullable = false, length = 500)
    private String htmlUrl;

    @Column(name = "default_branch", length = 255)
    private String defaultBranch;

    @Column(name = "language", length = 64)
    private String language;

    @Column(name = "is_private", nullable = false)
    private boolean privateRepo;

    @Column(name = "last_analysed_at")
    private Instant lastAnalysedAt;
}