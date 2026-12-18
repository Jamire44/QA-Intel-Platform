CREATE TABLE release(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    project_id BIGINT NOT NULL references project(id),
    jira_id TEXT UNIQUE NOT NULL,
    name TEXT NOT NULL,
    planned_release_date DATE,
    released BOOLEAN NOT NULL
);