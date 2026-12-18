CREATE TABLE jira_issue(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    jira_issue_id BIGINT UNIQUE NOT NULL,
    issue_key TEXT UNIQUE NOT NULL,
    testrail_case_id TEXT NOT NULL,
    summary TEXT,
    issue_type TEXT NOT NULL,
    status TEXT NOT NULL,
    priority TEXT NOT NULL,
    created DATE NOT NULL,
    updated DATE,
    closed DATE
);