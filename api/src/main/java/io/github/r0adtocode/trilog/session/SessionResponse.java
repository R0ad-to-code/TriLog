package io.github.r0adtocode.trilog.session;

import java.time.Instant;
import java.time.LocalDate;

/** What the API returns. It never exposes the entity itself, so the JSON contract and the table can evolve separately. */
public record SessionResponse(
        Long id,
        LocalDate sessionDate,
        Discipline discipline,
        Integer durationSeconds,
        Integer distanceMeters,
        Integer perceivedEffort,
        String notes,
        Instant createdAt,
        Instant updatedAt) {}
