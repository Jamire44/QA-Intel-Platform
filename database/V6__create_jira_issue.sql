CREATE TABLE jira_issue(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    jira_issue_id TEXT UNIQUE NOT NULL,
    issue_key TEXT UNIQUE NOT NULL,
    summary TEXT,
    issue_type TEXT NOT NULL,
    status TEXT NOT NULL,
    priority TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ
);