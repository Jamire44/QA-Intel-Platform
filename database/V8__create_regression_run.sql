CREATE TABLE regression(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    release_id BIGINT NOT NULL references release(id),
    run_id BIGINT UNIQUE NOT NULL,
    framework TEXT NOT NULL,
    run_state TEXT NOT NULL,
    passed_count INTEGER NOT NULL CHECK (passed_count >= 0),
    failed_count INTEGER NOT NULL CHECK (failed_count >= 0),
    skipped_count INTEGER NOT NULL CHECK (skipped_count >= 0),
    aborted_count INTEGER NOT NULL CHECK (aborted_count >= 0),
    finished_at TIMESTAMPTZ
);