CREATE TABLE assessment_snapshot(

    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    assessment_id BIGINT UNIQUE NOT NULL references assessment(id),

    -- Jira Evidence

    total_jira_qa_workitems INTEGER CHECK (total_jira_qa_workitems >= 0),
    closed_jira_qa_workitems INTEGER CHECK (closed_jira_qa_workitems >= 0),
    total_jira_bugs INTEGER CHECK (total_jira_bugs >= 0),
    total_jira_closed_bugs INTEGER CHECK (total_jira_closed_bugs >= 0),
    remaining_jira_bugs_critical INTEGER CHECK (remaining_jira_bugs_critical >= 0),
    remaining_jira_bugs_high INTEGER CHECK (remaining_jira_bugs_high >= 0),
    remaining_jira_bugs_medium INTEGER CHECK (remaining_jira_bugs_medium >= 0),
    remaining_jira_bugs_low INTEGER CHECK (remaining_jira_bugs_low >= 0),
    jira_included BOOLEAN NOT NULL,
    jira_available TEXT NOT NULL,
    jira_exclusion_reason TEXT,

    -- Testrail Evidence

    total_testrail_passed INTEGER CHECK (total_testrail_passed >= 0),
    total_testrail_failed INTEGER CHECK (total_testrail_failed >= 0),
    total_testrail_blocked INTEGER CHECK (total_testrail_blocked >= 0),
    total_testrail_retest INTEGER CHECK (total_testrail_retest >= 0),
    total_testrail_untested INTEGER CHECK (total_testrail_untested >= 0),
    testrail_included BOOLEAN NOT NULL,
    testrail_available TEXT NOT NULL,
    testrail_exclusion_reason TEXT,

    -- ReadyAPI Evidence

    total_readyapi_passed INTEGER CHECK (total_readyapi_passed >= 0),
    total_readyapi_failed INTEGER CHECK (total_readyapi_failed >= 0),
    total_readyapi_skipped INTEGER CHECK (total_readyapi_skipped >= 0),
    total_readyapi_aborted INTEGER CHECK (total_readyapi_aborted >= 0),
    readyapi_included BOOLEAN NOT NULL,
    readyapi_available TEXT NOT NULL,
    readyapi_exclusion_reason TEXT,

    -- Playwright Evidence

    total_playwright_passed INTEGER CHECK (total_playwright_passed >= 0),
    total_playwright_failed INTEGER CHECK (total_playwright_failed >= 0),
    total_playwright_skipped INTEGER CHECK (total_playwright_skipped >= 0),
    total_playwright_aborted INTEGER CHECK (total_playwright_aborted >= 0),
    playwright_included BOOLEAN NOT NULL,
    playwright_available TEXT NOT NULL,
    playwright_exclusion_reason TEXT

);