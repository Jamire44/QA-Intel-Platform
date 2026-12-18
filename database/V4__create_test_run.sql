CREATE TABLE test_run(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    testrail_id TEXT UNIQUE NOT NULL,
    name TEXT NOT NULL,
    release_id BIGINT NOT NULL references release(id)
);