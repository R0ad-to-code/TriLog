package io.github.r0adtocode.trilog.session;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Checks the Bean Validation rules on their own, with the same validator Spring uses. */
class SessionRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    private static Set<String> invalidFields(SessionRequest request) {
        return validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    @Test
    void acceptsAValidRequest() {
        SessionRequest valid = new SessionRequest(LocalDate.of(2026, 12, 20), Discipline.SWIM, 1800, 2_000, 5, null);

        assertThat(invalidFields(valid)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 11, -3})
    void rejectsAnEffortOutsideOneToTen(int effort) {
        SessionRequest request =
                new SessionRequest(LocalDate.of(2026, 12, 20), Discipline.SWIM, 1800, 2_000, effort, null);

        assertThat(invalidFields(request)).containsExactly("perceivedEffort");
    }

    @Test
    void reportsEveryMissingOrInvalidField() {
        SessionRequest request = new SessionRequest(null, null, 0, -1, null, "x".repeat(1001));

        assertThat(invalidFields(request))
                .containsExactlyInAnyOrder(
                        "sessionDate", "discipline", "durationSeconds", "distanceMeters", "perceivedEffort", "notes");
    }
}
