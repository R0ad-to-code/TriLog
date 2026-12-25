package io.github.r0adtocode.trilog.session;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * One training session. The table is created by Flyway (V1__create_training_session.sql);
 * Hibernate only checks at startup that this mapping matches it (ddl-auto=validate).
 */
@Entity
@Table(name = "training_session")
public class TrainingSession {

    // The database generates the id (GENERATED ALWAYS AS IDENTITY).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    // STRING, never ORDINAL: with ORDINAL, reordering the enum would silently corrupt existing rows.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Discipline discipline;

    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds;

    @Column(name = "distance_meters", nullable = false)
    private Integer distanceMeters;

    // Short, not Integer: the column is SMALLINT and ddl-auto=validate rejects an INTEGER mapping.
    @Column(name = "perceived_effort", nullable = false)
    private Short perceivedEffort;

    @Column(length = 1000)
    private String notes;

    // Filled by Hibernate on insert and on each update.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Required by JPA, which instantiates entities by reflection. Not for application code. */
    protected TrainingSession() {}

    public TrainingSession(
            LocalDate sessionDate,
            Discipline discipline,
            Integer durationSeconds,
            Integer distanceMeters,
            Short perceivedEffort,
            String notes) {
        this.sessionDate = sessionDate;
        this.discipline = discipline;
        this.durationSeconds = durationSeconds;
        this.distanceMeters = distanceMeters;
        this.perceivedEffort = perceivedEffort;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Integer getDistanceMeters() {
        return distanceMeters;
    }

    public void setDistanceMeters(Integer distanceMeters) {
        this.distanceMeters = distanceMeters;
    }

    public Short getPerceivedEffort() {
        return perceivedEffort;
    }

    public void setPerceivedEffort(Short perceivedEffort) {
        this.perceivedEffort = perceivedEffort;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
