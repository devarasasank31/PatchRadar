package com.patchradar.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Pull request metadata as reported by GitHub at analysis time. */
@Entity
@Table(name = "pull_requests")
@Getter
@Setter
@NoArgsConstructor
public class PullRequestEntity {

    @Column(name = "repository_id", nullable = false)
    private java.util.UUID repositoryId;

    @Column(name = "number", nullable = false)
    private Integer number;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "author_login", length = 100)
    private String authorLogin;

    @Column(name = "state", length = 32)
    private String state;

    @Column(name = "base_ref", nullable = false, length = 255)
    private String baseRef;

    @Column(name = "head_ref", nullable = false, length = 255)
    private String headRef;

    @Column(name = "base_sha", length = 64)
    private String baseSha;

    @Column(name = "head_sha", length = 64)
    private String headSha;

    @Column(name = "html_url", length = 500)
    private String htmlUrl;

    @Column(name = "is_draft", nullable = false)
    private boolean draft;

    @Column(name = "mergeable")
    private Boolean mergeable;
}