package io.github.r0adtocode.trilog.session;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.r0adtocode.trilog.TestcontainersConfiguration;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * JPA slice test: only the persistence layer starts (no web layer), against a real PostgreSQL
 * from Testcontainers. Each test runs in a transaction that is rolled back afterwards.
 */
@DataJpaTest
@Import(TestcontainersConfiguration.class)
class TrainingSessionRepositoryTest {

    @Autowired
    private TrainingSessionRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void savesAndReadsBackASession() {
        TrainingSession saved = repository.saveAndFlush(
                new TrainingSession(LocalDate.of(2026, 12, 20), Discipline.RUN, 3600, 10_000, (short) 6, "Easy run"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(TrainingSession::getDiscipline, TrainingSession::getPerceivedEffort)
                .containsExactly(Discipline.RUN, (short) 6);
    }

    @Test
    void storesTheDisciplineAsItsName() {
        TrainingSession saved = repository.saveAndFlush(
                new TrainingSession(LocalDate.of(2026, 12, 21), Discipline.SWIM, 1800, 2_000, (short) 5, null));

        String stored = jdbcTemplate.queryForObject(
                "SELECT discipline FROM training_session WHERE id = ?", String.class, saved.getId());
        assertThat(stored).isEqualTo("SWIM");
    }

    @Test
    void returnsAPageSortedByDateDescending() {
        repository.save(new TrainingSession(LocalDate.of(2026, 12, 1), Discipline.BIKE, 5400, 40_000, (short) 7, null));
        repository.save(new TrainingSession(LocalDate.of(2026, 12, 3), Discipline.RUN, 2400, 6_000, (short) 4, null));
        repository.save(new TrainingSession(LocalDate.of(2026, 12, 2), Discipline.SWIM, 1800, 2_000, (short) 5, null));

        Page<TrainingSession> page =
                repository.findAll(PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "sessionDate")));

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent())
                .extracting(TrainingSession::getSessionDate)
                .containsExactly(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 2));
    }
}
