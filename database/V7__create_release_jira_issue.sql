--  Which issue belongs to which release
--  Junction table

CREATE TABLE release_issue_junction(
    release_id BIGINT references release(id),
    issue_id BIGINT references jira_issue(id),
    PRIMARY KEY (release_id, issue_id)
);