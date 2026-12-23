-- A training session: one swim, bike or run workout.
-- Units are integers on purpose: seconds and metres avoid floating-point rounding issues.
CREATE TABLE training_session (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    session_date     DATE         NOT NULL,
    discipline       VARCHAR(10)  NOT NULL,
    duration_seconds INTEGER      NOT NULL,
    distance_meters  INTEGER      NOT NULL,
    perceived_effort SMALLINT     NOT NULL,
    notes            VARCHAR(1000),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),

    -- Defence in depth: Bean Validation checks these in the API (milestone 2),
    -- and the database still refuses bad data that bypasses the API.
    CONSTRAINT chk_training_session_discipline CHECK (discipline IN ('SWIM', 'BIKE', 'RUN')),
    CONSTRAINT chk_training_session_duration   CHECK (duration_seconds > 0),
    CONSTRAINT chk_training_session_distance   CHECK (distance_meters >= 0),
    CONSTRAINT chk_training_session_effort     CHECK (perceived_effort BETWEEN 1 AND 10)
);

-- The statistics (milestone 4) filter and group by date.
CREATE INDEX idx_training_session_date ON training_session (session_date);
