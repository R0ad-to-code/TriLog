package io.github.r0adtocode.trilog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TrilogApiApplicationTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void contextLoads() {
        // Fails if the Spring context cannot start, e.g. the database is unreachable or a migration is broken.
    }

    @Test
    void flywayAppliesTheInitialMigration() {
        Integer applied = jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE version = '1' AND success", Integer.class);

        assertThat(applied).isEqualTo(1);
    }

    @Test
    void databaseRejectsAnEffortOutsideOneToTen() {
        // The CHECK constraint is our last line of defence, even if the API validation is bypassed.
        String insert = """
                INSERT INTO training_session
                    (session_date, discipline, duration_seconds, distance_meters, perceived_effort)
                VALUES (CURRENT_DATE, 'RUN', 1800, 5000, ?)
                """;

        assertThat(jdbc.update(insert, 7)).isEqualTo(1);
        assertThatThrownBy(() -> jdbc.update(insert, 11)).hasMessageContaining("chk_training_session_effort");
    }
}
