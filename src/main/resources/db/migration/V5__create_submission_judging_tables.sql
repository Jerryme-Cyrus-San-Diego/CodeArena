CREATE TABLE arena_submission (
    id UUID PRIMARY KEY,
    author_account_id UUID NOT NULL,
    problem_id UUID NOT NULL,
    source_code TEXT NOT NULL,
    language VARCHAR(16) NOT NULL,
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(16) NOT NULL,
    verdict VARCHAR(32),
    execution_time_millis BIGINT,
    memory_used_bytes BIGINT,
    dispatch_version INTEGER NOT NULL DEFAULT 1,
    lease_expires_at TIMESTAMP WITH TIME ZONE,
    entity_version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_arena_submission_author
        FOREIGN KEY (author_account_id) REFERENCES arena_account (id) ON DELETE RESTRICT,
    CONSTRAINT fk_arena_submission_problem
        FOREIGN KEY (problem_id) REFERENCES arena_problem (id) ON DELETE RESTRICT,
    CONSTRAINT ck_arena_submission_language CHECK (language = 'JAVA'),
    CONSTRAINT ck_arena_submission_status CHECK (
        status IN ('SUBMITTED', 'QUEUED', 'COMPILING', 'JUDGING', 'COMPLETED', 'FAILED')
    ),
    CONSTRAINT ck_arena_submission_verdict CHECK (
        verdict IS NULL OR verdict IN (
            'ACCEPTED', 'WRONG_ANSWER', 'COMPILATION_ERROR', 'TIME_LIMIT_EXCEEDED',
            'MEMORY_LIMIT_EXCEEDED', 'RUNTIME_ERROR', 'INTERNAL_ERROR'
        )
    ),
    CONSTRAINT ck_arena_submission_dispatch_version CHECK (dispatch_version > 0),
    CONSTRAINT ck_arena_submission_metrics CHECK (
        (execution_time_millis IS NULL OR execution_time_millis >= 0)
        AND (memory_used_bytes IS NULL OR memory_used_bytes >= 0)
    )
);

CREATE INDEX ix_arena_submission_author_time
    ON arena_submission (author_account_id, submitted_at DESC, id);

CREATE INDEX ix_arena_submission_stale_lease
    ON arena_submission (status, lease_expires_at);

CREATE TABLE arena_judging_outbox (
    id UUID PRIMARY KEY,
    submission_id UUID NOT NULL,
    dispatch_version INTEGER NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    published_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_arena_judging_outbox_submission
        FOREIGN KEY (submission_id) REFERENCES arena_submission (id) ON DELETE CASCADE,
    CONSTRAINT uk_arena_judging_outbox_dispatch UNIQUE (submission_id, dispatch_version),
    CONSTRAINT ck_arena_judging_outbox_dispatch_version CHECK (dispatch_version > 0)
);

CREATE INDEX ix_arena_judging_outbox_pending
    ON arena_judging_outbox (published_at, created_at);

CREATE TABLE arena_judging_attempt (
    id UUID PRIMARY KEY,
    submission_id UUID NOT NULL,
    attempt_number INTEGER NOT NULL,
    status VARCHAR(16) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_arena_judging_attempt_submission
        FOREIGN KEY (submission_id) REFERENCES arena_submission (id) ON DELETE CASCADE,
    CONSTRAINT uk_arena_judging_attempt_number UNIQUE (submission_id, attempt_number),
    CONSTRAINT ck_arena_judging_attempt_number CHECK (attempt_number > 0),
    CONSTRAINT ck_arena_judging_attempt_status CHECK (status IN ('RUNNING', 'COMPLETED', 'FAILED'))
);

CREATE INDEX ix_arena_judging_attempt_submission
    ON arena_judging_attempt (submission_id, attempt_number);

CREATE TABLE arena_test_case_result (
    id UUID PRIMARY KEY,
    judging_attempt_id UUID NOT NULL,
    test_case_id UUID NOT NULL,
    verdict VARCHAR(24) NOT NULL,
    execution_time_millis BIGINT,
    memory_used_bytes BIGINT,
    completed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_arena_test_case_result_attempt
        FOREIGN KEY (judging_attempt_id) REFERENCES arena_judging_attempt (id) ON DELETE CASCADE,
    CONSTRAINT fk_arena_test_case_result_test_case
        FOREIGN KEY (test_case_id) REFERENCES arena_problem_test_case (id) ON DELETE RESTRICT,
    CONSTRAINT uk_arena_test_case_result_attempt_case UNIQUE (judging_attempt_id, test_case_id),
    CONSTRAINT ck_arena_test_case_result_verdict CHECK (
        verdict IN ('ACCEPTED', 'WRONG_ANSWER', 'TIME_LIMIT_EXCEEDED', 'MEMORY_LIMIT_EXCEEDED', 'RUNTIME_ERROR')
    ),
    CONSTRAINT ck_arena_test_case_result_metrics CHECK (
        (execution_time_millis IS NULL OR execution_time_millis >= 0)
        AND (memory_used_bytes IS NULL OR memory_used_bytes >= 0)
    )
);

CREATE INDEX ix_arena_test_case_result_attempt
    ON arena_test_case_result (judging_attempt_id);
