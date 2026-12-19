CREATE TABLE sync_job(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    started_at TIMESTAMPTZ NOT NULL,
    finished_at TIMESTAMPTZ CHECK (finished_at >= started_at),
    status TEXT NOT NULL
);