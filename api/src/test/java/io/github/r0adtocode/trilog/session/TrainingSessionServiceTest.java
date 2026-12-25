package io.github.r0adtocode.trilog.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

/**
 * Unit test: no Spring context, no database. The repository is a Mockito mock; the mapper is the
 * real MapStruct-generated class, because mocking a mapper would test nothing.
 */
@ExtendWith(MockitoExtension.class)
class TrainingSessionServiceTest {

    @Mock
    private TrainingSessionRepository repository;

    private TrainingSessionService service;

    @BeforeEach
    void setUp() {
        service = new TrainingSessionService(repository, new TrainingSessionMapperImpl());
    }

    private static SessionRequest request(int effort) {
        return new SessionRequest(LocalDate.of(2026, 12, 20), Discipline.BIKE, 5400, 40_000, effort, "Hills");
    }

    private static TrainingSession existingSession() {
        return new TrainingSession(LocalDate.of(2026, 12, 1), Discipline.RUN, 1800, 5_000, (short) 3, null);
    }

    @Test
    void createSavesTheMappedEntityAndReturnsIt() {
        when(repository.save(any(TrainingSession.class))).then(returnsFirstArg());

        SessionResponse response = service.create(request(7));

        ArgumentCaptor<TrainingSession> saved = ArgumentCaptor.forClass(TrainingSession.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getPerceivedEffort()).isEqualTo((short) 7);
        assertThat(response.discipline()).isEqualTo(Discipline.BIKE);
        assertThat(response.perceivedEffort()).isEqualTo(7);
    }

    @Test
    void getThrowsWhenTheSessionDoesNotExist() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(SessionNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void listMapsEveryEntityOfThePage() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(existingSession()), pageable, 1));

        Page<SessionResponse> page = service.list(pageable);

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent()).extracting(SessionResponse::discipline).containsExactly(Discipline.RUN);
    }

    @Test
    void updateCopiesTheRequestOntoTheExistingEntity() {
        TrainingSession existing = existingSession();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.saveAndFlush(existing)).thenReturn(existing);

        SessionResponse response = service.update(1L, request(9));

        assertThat(existing.getDiscipline()).isEqualTo(Discipline.BIKE);
        assertThat(existing.getNotes()).isEqualTo("Hills");
        assertThat(response.perceivedEffort()).isEqualTo(9);
    }

    @Test
    void deleteDoesNothingWhenTheSessionDoesNotExist() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(42L)).isInstanceOf(SessionNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}
