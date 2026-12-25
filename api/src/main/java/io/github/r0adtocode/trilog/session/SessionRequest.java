package io.github.r0adtocode.trilog.session;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Body of POST and PUT /api/sessions. The rules mirror the database CHECK constraints: they give
 * the client a clear 400, while the database stays the last line of defence.
 */
public record SessionRequest(
        @NotNull LocalDate sessionDate,
        @NotNull Discipline discipline,
        @NotNull @Positive Integer durationSeconds,
        @NotNull @PositiveOrZero Integer distanceMeters,
        @NotNull @Min(1) @Max(10) Integer perceivedEffort,
        @Size(max = 1000) String notes) {}
