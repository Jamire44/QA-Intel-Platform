CREATE TABLE sync_attempt (

    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sync_job_id BIGINT NOT NULL references sync_job(id),
    project_id BIGINT NOT NULL references project(id),
    source_identifier TEXT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    finished_at TIMESTAMPTZ CHECK (finished_at >= started_at),
    prev_cursor TIMESTAMPTZ,
    new_cursor TIMESTAMPTZ,
    attempt TEXT NOT NULL,
    error TEXT

);