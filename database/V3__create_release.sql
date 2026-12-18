CREATE TABLE release(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    jira_id TEXT UNIQUE NOT NULL,
    name TEXT NOT NULL,
    planned_release_date DATE,
    released BOOLEAN NOT NULL,
    project_id BIGINT NOT NULL references project(id)
);