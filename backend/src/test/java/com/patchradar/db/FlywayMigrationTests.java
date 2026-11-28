package com.patchradar.db;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Guards the Flyway history: every migration must be applied cleanly and the
 * baseline tables must exist before any code touches them.
 */
@SpringBootTest
@ActiveProfiles("test")
class FlywayMigrationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void baselineMigrationIsApplied() {
        List<Map<String, Object>> history = jdbcTemplate.queryForList(
                "SELECT version, description, success FROM flyway_schema_history "
                        + "WHERE version IS NOT NULL ORDER BY installed_rank");

        assertThat(history).isNotEmpty();
        Map<String, Object> baseline = history.get(0);
        assertThat(baseline.get("version")).isEqualTo("1");
        assertThat(baseline.get("description").toString()).contains("init core schema");
        assertThat(baseline.get("success")).isEqualTo(Boolean.TRUE);
    }

    @Test
    void coreTablesExistWithExpectedColumns() {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'",
                String.class);

        assertThat(tables)
                .contains("repositories", "pull_requests", "analyses");

        List<String> analysisColumns = jdbcTemplate.queryForList(
                "SELECT column_name FROM information_schema.columns WHERE table_name = 'analyses'",
                String.class);

        assertThat(analysisColumns)
                .contains("risk_score", "risk_level", "status", "repository_full_name");
    }

    @Test
    void repositoryUniquenessConstraintIsEnforced() {
        String insert = "INSERT INTO repositories (id, owner, name, full_name, html_url, is_private, created_at, updated_at) "
                + "VALUES (RANDOM_UUID(), 'octo', 'demo', 'octo/demo', 'https://github.com/octo/demo', FALSE, now(), now())";

        jdbcTemplate.update(insert);

        assertThatThrownBy(() -> jdbcTemplate.update(insert))
                .isInstanceOf(DataAccessException.class);
    }
}
