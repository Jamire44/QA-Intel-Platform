CREATE TABLE test(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    test_run_id BIGINT NOT NULL references test_run(id),
    testrail_test_id TEXT UNIQUE NOT NULL,
    testrail_case_id TEXT NOT NULL,
    status TEXT NOT NULL, -- Going to store the wording of the result. e.g. 1: 'PASSED', 2: 'FAILED'
    latest_result_time TIMESTAMPTZ
);