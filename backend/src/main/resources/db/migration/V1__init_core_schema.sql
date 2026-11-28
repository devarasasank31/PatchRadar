-- ---------------------------------------------------------------------------
-- PatchRadar baseline schema
--
-- Core identity tables: repositories, pull requests and the analyses that
-- combine them. Detail tables (changed files, symbols, dependencies, risk
-- findings, ...) are introduced by follow-up migrations together with their
-- persistence model.
--
-- Conventions:
--   * surrogate UUID primary keys assigned by the application
--   * all timestamps stored in UTC (TIMESTAMP WITH TIME ZONE)
--   * soft reference from analyses to repository/pull request so a saved
--     report can always be reopened even if GitHub is unreachable
-- ---------------------------------------------------------------------------

CREATE TABLE repositories (
    id               UUID                      NOT NULL,
    provider         VARCHAR(16)               NOT NULL DEFAULT 'github',
    owner            VARCHAR(100)              NOT NULL,
    name             VARCHAR(200)              NOT NULL,
    full_name        VARCHAR(320)              NOT NULL,
    html_url         VARCHAR(500)              NOT NULL,
    default_branch   VARCHAR(255),
    language         VARCHAR(64),
    is_private       BOOLEAN                   NOT NULL DEFAULT FALSE,
    last_analysed_at TIMESTAMP WITH TIME ZONE,
    created_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_repositories PRIMARY KEY (id),
    CONSTRAINT uq_repositories_owner_name UNIQUE (owner, name),
    CONSTRAINT ck_repositories_visibility CHECK (is_private IN (TRUE, FALSE))
);

CREATE INDEX idx_repositories_full_name ON repositories (full_name);
CREATE INDEX idx_repositories_last_analysed ON repositories (last_analysed_at DESC);

CREATE TABLE pull_requests (
    id            UUID                      NOT NULL,
    repository_id UUID                      NOT NULL,
    number        INTEGER                   NOT NULL,
    title         VARCHAR(500)              NOT NULL,
    author_login  VARCHAR(100),
    state         VARCHAR(32),
    base_ref      VARCHAR(255)              NOT NULL,
    head_ref      VARCHAR(255)              NOT NULL,
    base_sha      VARCHAR(64),
    head_sha      VARCHAR(64),
    html_url      VARCHAR(500),
    is_draft      BOOLEAN                   NOT NULL DEFAULT FALSE,
    mergeable     BOOLEAN,
    created_at    TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_pull_requests PRIMARY KEY (id),
    CONSTRAINT uq_pull_requests_repository_number UNIQUE (repository_id, number),
    CONSTRAINT fk_pull_requests_repository
        FOREIGN KEY (repository_id) REFERENCES repositories (id) ON DELETE CASCADE,
    CONSTRAINT ck_pull_requests_number CHECK (number > 0)
);

CREATE INDEX idx_pull_requests_repository ON pull_requests (repository_id);
CREATE INDEX idx_pull_requests_state ON pull_requests (state);

CREATE TABLE analyses (
    id                     UUID                      NOT NULL,
    repository_id          UUID,
    pull_request_id        UUID,
    repository_full_name   VARCHAR(320)              NOT NULL,
    pull_request_number    INTEGER                   NOT NULL,
    pull_request_title     VARCHAR(500),
    pull_request_author    VARCHAR(100),
    pull_request_url       VARCHAR(500),
    base_ref               VARCHAR(255),
    head_ref               VARCHAR(255),
    base_sha               VARCHAR(64),
    head_sha               VARCHAR(64),
    status                 VARCHAR(32)               NOT NULL DEFAULT 'PENDING',
    risk_score             INTEGER,
    risk_level             VARCHAR(16),
    confidence             VARCHAR(16),
    changed_files_count    INTEGER                   NOT NULL DEFAULT 0,
    added_lines            INTEGER                   NOT NULL DEFAULT 0,
    deleted_lines          INTEGER                   NOT NULL DEFAULT 0,
    patch_available        BOOLEAN                   NOT NULL DEFAULT FALSE,
    source_mode            VARCHAR(32),
    ai_summary             VARCHAR(4000),
    ai_status              VARCHAR(32),
    error_code             VARCHAR(64),
    error_message          VARCHAR(4000),
    analysis_duration_ms   BIGINT,
    started_at             TIMESTAMP WITH TIME ZONE,
    completed_at           TIMESTAMP WITH TIME ZONE,
    created_at             TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at             TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_analyses PRIMARY KEY (id),
    CONSTRAINT fk_analyses_repository
        FOREIGN KEY (repository_id) REFERENCES repositories (id) ON DELETE SET NULL,
    CONSTRAINT fk_analyses_pull_request
        FOREIGN KEY (pull_request_id) REFERENCES pull_requests (id) ON DELETE SET NULL,
    CONSTRAINT ck_analyses_status
        CHECK (status IN ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED')),
    CONSTRAINT ck_analyses_risk_level
        CHECK (risk_level IS NULL OR risk_level IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT ck_analyses_risk_score CHECK (risk_score IS NULL OR risk_score BETWEEN 0 AND 100)
);

CREATE INDEX idx_analyses_created_at ON analyses (created_at DESC);
CREATE INDEX idx_analyses_repository_full_name ON analyses (repository_full_name);
CREATE INDEX idx_analyses_status ON analyses (status);
CREATE INDEX idx_analyses_risk_level ON analyses (risk_level);
CREATE INDEX idx_analyses_pull_request_number ON analyses (pull_request_number);
