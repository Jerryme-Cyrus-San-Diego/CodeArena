CREATE TABLE arena_problem (
    id UUID PRIMARY KEY,
    author_account_id UUID NOT NULL,
    title VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    input_format TEXT NOT NULL,
    output_format TEXT NOT NULL,
    problem_constraints TEXT NOT NULL,
    difficulty VARCHAR(16) NOT NULL,
    supported_language VARCHAR(24) NOT NULL DEFAULT 'JAVA',
    time_limit_millis BIGINT NOT NULL,
    memory_limit_bytes BIGINT NOT NULL,
    publication_status VARCHAR(24) NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_arena_problem_author
        FOREIGN KEY (author_account_id) REFERENCES arena_account (id) ON DELETE RESTRICT,
    CONSTRAINT ck_arena_problem_difficulty CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
    CONSTRAINT ck_arena_problem_language CHECK (supported_language = 'JAVA'),
    CONSTRAINT ck_arena_problem_limits CHECK (time_limit_millis > 0 AND memory_limit_bytes > 0),
    CONSTRAINT ck_arena_problem_publication_status CHECK (
        publication_status IN ('DRAFT', 'PENDING_REVIEW', 'PUBLISHED', 'REJECTED', 'ARCHIVED')
    )
);

CREATE INDEX ix_arena_problem_published_difficulty_title
    ON arena_problem (publication_status, difficulty, title, id);

CREATE TABLE arena_problem_test_case (
    id UUID PRIMARY KEY,
    problem_id UUID NOT NULL,
    sort_order INTEGER NOT NULL,
    visibility VARCHAR(16) NOT NULL,
    input TEXT NOT NULL,
    expected_output TEXT NOT NULL,
    CONSTRAINT fk_arena_problem_test_case_problem
        FOREIGN KEY (problem_id) REFERENCES arena_problem (id) ON DELETE CASCADE,
    CONSTRAINT ck_arena_problem_test_case_visibility CHECK (visibility IN ('SAMPLE', 'HIDDEN')),
    CONSTRAINT ck_arena_problem_test_case_sort_order CHECK (sort_order >= 0),
    CONSTRAINT uk_arena_problem_test_case_order UNIQUE (problem_id, visibility, sort_order)
);

CREATE TABLE arena_problem_hint (
    id UUID PRIMARY KEY,
    problem_id UUID NOT NULL,
    sort_order INTEGER NOT NULL,
    content VARCHAR(2000) NOT NULL,
    CONSTRAINT fk_arena_problem_hint_problem
        FOREIGN KEY (problem_id) REFERENCES arena_problem (id) ON DELETE CASCADE,
    CONSTRAINT ck_arena_problem_hint_sort_order CHECK (sort_order >= 0),
    CONSTRAINT uk_arena_problem_hint_order UNIQUE (problem_id, sort_order)
);

CREATE TABLE arena_problem_review (
    id UUID PRIMARY KEY,
    problem_id UUID NOT NULL,
    reviewer_account_id UUID NOT NULL,
    decision VARCHAR(16) NOT NULL,
    feedback VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_arena_problem_review_problem
        FOREIGN KEY (problem_id) REFERENCES arena_problem (id) ON DELETE CASCADE,
    CONSTRAINT fk_arena_problem_review_reviewer
        FOREIGN KEY (reviewer_account_id) REFERENCES arena_account (id) ON DELETE RESTRICT,
    CONSTRAINT ck_arena_problem_review_decision CHECK (decision IN ('APPROVE', 'REJECT'))
);

CREATE INDEX ix_arena_problem_review_problem_time
    ON arena_problem_review (problem_id, created_at);
