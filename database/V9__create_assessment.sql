CREATE TABLE assessment(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    release_id BIGINT NOT NULL REFERENCES release(id),
    overall_score NUMERIC(5,2) NOT NULL CHECK (overall_score >= 0 AND overall_score <= 100),
    assessment_timestamp TIMESTAMPTZ NOT NULL,
    score_version INTEGER NOT NULL
);