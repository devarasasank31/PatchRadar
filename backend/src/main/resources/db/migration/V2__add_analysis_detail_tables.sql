-- ---------------------------------------------------------------------------
-- Analysis detail tables + API client identities.
--
-- Together with V1 this completes the PatchRadar schema: every analysis
-- result is persisted so a report can be reopened without re-running the
-- pipeline.
--
-- Large payloads (source snippets, patches, summaries) are stored as bounded VARCHAR and
-- truncated by the application before persistence; full source files are never
-- stored.
-- ---------------------------------------------------------------------------

CREATE TABLE users (
    id             UUID                      NOT NULL,
    username       VARCHAR(100)              NOT NULL,
    display_name   VARCHAR(200),
    role           VARCHAR(32)               NOT NULL DEFAULT 'api_client',
    api_key_hash   VARCHAR(128),
    last_seen_at   TIMESTAMP WITH TIME ZONE,
    created_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT ck_users_role CHECK (role IN ('API_CLIENT', 'ADMIN', 'SERVICE'))
);

CREATE TABLE changed_files (
    id               UUID                      NOT NULL,
    analysis_id      UUID                      NOT NULL,
    path             VARCHAR(1000)             NOT NULL,
    previous_path    VARCHAR(1000),
    change_status    VARCHAR(16)               NOT NULL,
    additions        INTEGER                   NOT NULL DEFAULT 0,
    deletions        INTEGER                   NOT NULL DEFAULT 0,
    changes          INTEGER                   NOT NULL DEFAULT 0,
    patch            VARCHAR(20000),
    patch_truncated  BOOLEAN                   NOT NULL DEFAULT FALSE,
    language         VARCHAR(64),
    category         VARCHAR(32),
    risk_level       VARCHAR(16),
    risk_score       INTEGER,
    is_binary        BOOLEAN                   NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_changed_files PRIMARY KEY (id),
    CONSTRAINT uq_changed_files_analysis_path UNIQUE (analysis_id, path),
    CONSTRAINT fk_changed_files_analysis
        FOREIGN KEY (analysis_id) REFERENCES analyses (id) ON DELETE CASCADE,
    CONSTRAINT ck_changed_files_status
        CHECK (change_status IN ('ADDED', 'MODIFIED', 'REMOVED', 'RENAMED', 'COPIED', 'CHANGED')),
    CONSTRAINT ck_changed_files_counters
        CHECK (additions >= 0 AND deletions >= 0 AND changes >= 0),
    CONSTRAINT ck_changed_files_risk
        CHECK (risk_score IS NULL OR risk_score BETWEEN 0 AND 100)
);

CREATE INDEX idx_changed_files_analysis ON changed_files (analysis_id);
CREATE INDEX idx_changed_files_status ON changed_files (analysis_id, change_status);
CREATE INDEX idx_changed_files_category ON changed_files (analysis_id, category);

CREATE TABLE code_symbols (
    id                 UUID                      NOT NULL,
    analysis_id        UUID                      NOT NULL,
    file_path          VARCHAR(1000)             NOT NULL,
    symbol_kind        VARCHAR(32)               NOT NULL,
    name               VARCHAR(300)              NOT NULL,
    qualified_name     VARCHAR(600),
    signature          VARCHAR(1000),
    package_name       VARCHAR(400),
    enclosing_class    VARCHAR(600),
    start_line         INTEGER                   NOT NULL,
    end_line           INTEGER,
    modifiers          VARCHAR(300),
    annotations        VARCHAR(2000),
    is_spring_component BOOLEAN                  NOT NULL DEFAULT FALSE,
    endpoint_method    VARCHAR(10),
    endpoint_path      VARCHAR(500),
    source_snippet     VARCHAR(4000),
    created_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_code_symbols PRIMARY KEY (id),
    CONSTRAINT uq_code_symbols_anchor
        UNIQUE (analysis_id, file_path, start_line, name),
    CONSTRAINT fk_code_symbols_analysis
        FOREIGN KEY (analysis_id) REFERENCES analyses (id) ON DELETE CASCADE,
    CONSTRAINT ck_code_symbols_line CHECK (start_line >= 0)
);

CREATE INDEX idx_code_symbols_analysis ON code_symbols (analysis_id);
CREATE INDEX idx_code_symbols_name ON code_symbols (analysis_id, name);
CREATE INDEX idx_code_symbols_kind ON code_symbols (analysis_id, symbol_kind);

CREATE TABLE dependencies (
    id             UUID                      NOT NULL,
    analysis_id    UUID                      NOT NULL,
    source_path    VARCHAR(1000)             NOT NULL,
    source_symbol  VARCHAR(600),
    target_path    VARCHAR(1000)             NOT NULL,
    target_symbol  VARCHAR(600),
    relationship   VARCHAR(32)               NOT NULL,
    target_scope   VARCHAR(16)               NOT NULL DEFAULT 'INTERNAL',
    line           INTEGER,
    confidence     VARCHAR(16)               NOT NULL DEFAULT 'HIGH',
    created_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_dependencies PRIMARY KEY (id),
    CONSTRAINT fk_dependencies_analysis
        FOREIGN KEY (analysis_id) REFERENCES analyses (id) ON DELETE CASCADE,
    CONSTRAINT ck_dependencies_relationship
        CHECK (relationship IN ('IMPORTS', 'EXTENDS', 'IMPLEMENTS', 'INJECTS', 'CALLS',
                                'DEFINES_ENDPOINT', 'REFERENCES', 'TESTS')),
    CONSTRAINT ck_dependencies_scope
        CHECK (target_scope IN ('INTERNAL', 'EXTERNAL', 'UNKNOWN')),
    CONSTRAINT ck_dependencies_confidence
        CHECK (confidence IN ('HIGH', 'MEDIUM', 'LOW'))
);

CREATE INDEX idx_dependencies_analysis ON dependencies (analysis_id);
CREATE INDEX idx_dependencies_source ON dependencies (analysis_id, source_path);
CREATE INDEX idx_dependencies_target ON dependencies (analysis_id, target_path);
CREATE INDEX idx_dependencies_relationship ON dependencies (analysis_id, relationship);

CREATE TABLE impact_findings (
    id                UUID                      NOT NULL,
    analysis_id       UUID                      NOT NULL,
    changed_path      VARCHAR(1000)             NOT NULL,
    affected_path     VARCHAR(1000)             NOT NULL,
    affected_component VARCHAR(64),
    relation          VARCHAR(16)               NOT NULL,
    depth             INTEGER                   NOT NULL,
    confidence        VARCHAR(16)               NOT NULL,
    reason            VARCHAR(1000),
    dependency_path   VARCHAR(4000),
    created_at        TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_impact_findings PRIMARY KEY (id),
    CONSTRAINT uq_impact_findings_anchor
        UNIQUE (analysis_id, changed_path, affected_path),
    CONSTRAINT fk_impact_findings_analysis
        FOREIGN KEY (analysis_id) REFERENCES analyses (id) ON DELETE CASCADE,
    CONSTRAINT ck_impact_findings_relation
        CHECK (relation IN ('DIRECT', 'INDIRECT')),
    CONSTRAINT ck_impact_findings_depth CHECK (depth >= 1),
    CONSTRAINT ck_impact_findings_confidence
        CHECK (confidence IN ('HIGH', 'MEDIUM', 'LOW'))
);

CREATE INDEX idx_impact_findings_analysis ON impact_findings (analysis_id);
CREATE INDEX idx_impact_findings_affected ON impact_findings (analysis_id, affected_path);

CREATE TABLE risk_findings (
    id                 UUID                      NOT NULL,
    analysis_id        UUID                      NOT NULL,
    factor_key         VARCHAR(64)               NOT NULL,
    title              VARCHAR(200)              NOT NULL,
    description        VARCHAR(4000),
    score_contribution INTEGER                   NOT NULL,
    weight             DECIMAL(6, 2)             NOT NULL,
    level              VARCHAR(16)               NOT NULL,
    explanation        VARCHAR(4000),
    evidence           VARCHAR(4000),
    created_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_risk_findings PRIMARY KEY (id),
    CONSTRAINT uq_risk_findings_factor UNIQUE (analysis_id, factor_key),
    CONSTRAINT fk_risk_findings_analysis
        FOREIGN KEY (analysis_id) REFERENCES analyses (id) ON DELETE CASCADE,
    CONSTRAINT ck_risk_findings_level
        CHECK (level IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT ck_risk_findings_contribution CHECK (score_contribution >= 0)
);

CREATE INDEX idx_risk_findings_analysis ON risk_findings (analysis_id);

CREATE TABLE test_recommendations (
    id                  UUID                      NOT NULL,
    analysis_id         UUID                      NOT NULL,
    test_name           VARCHAR(300)              NOT NULL,
    test_type           VARCHAR(32)               NOT NULL,
    priority            VARCHAR(16)               NOT NULL,
    rationale           VARCHAR(4000)                      NOT NULL,
    related_path        VARCHAR(1000),
    related_symbol      VARCHAR(600),
    existing_test_path  VARCHAR(1000),
    existing_test_found BOOLEAN                   NOT NULL DEFAULT FALSE,
    sort_order          INTEGER                   NOT NULL DEFAULT 0,
    created_at          TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_test_recommendations PRIMARY KEY (id),
    CONSTRAINT uq_test_recommendations_anchor
        UNIQUE (analysis_id, test_name, related_path),
    CONSTRAINT fk_test_recommendations_analysis
        FOREIGN KEY (analysis_id) REFERENCES analyses (id) ON DELETE CASCADE,
    CONSTRAINT ck_test_recommendations_priority
        CHECK (priority IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT ck_test_recommendations_type
        CHECK (test_type IN ('UNIT', 'INTEGRATION', 'CONTRACT', 'ENDPOINT', 'REGRESSION', 'MANUAL'))
);

CREATE INDEX idx_test_recommendations_analysis ON test_recommendations (analysis_id);
CREATE INDEX idx_test_recommendations_priority ON test_recommendations (analysis_id, priority);

CREATE TABLE analysis_events (
    id           UUID                      NOT NULL,
    analysis_id  UUID                      NOT NULL,
    stage        VARCHAR(64)               NOT NULL,
    level        VARCHAR(16)               NOT NULL DEFAULT 'INFO',
    message      VARCHAR(4000)                      NOT NULL,
    details      VARCHAR(4000),
    created_at   TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_analysis_events PRIMARY KEY (id),
    CONSTRAINT fk_analysis_events_analysis
        FOREIGN KEY (analysis_id) REFERENCES analyses (id) ON DELETE CASCADE,
    CONSTRAINT ck_analysis_events_level
        CHECK (level IN ('INFO', 'WARN', 'ERROR'))
);

CREATE INDEX idx_analysis_events_analysis ON analysis_events (analysis_id, created_at);
