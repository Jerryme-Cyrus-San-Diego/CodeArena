CREATE TABLE arena_admin_permission (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL,
    permission VARCHAR(32) NOT NULL,
    granted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_arena_admin_permission_account
        FOREIGN KEY (account_id) REFERENCES arena_account (id) ON DELETE CASCADE,
    CONSTRAINT uk_arena_admin_permission UNIQUE (account_id, permission),
    CONSTRAINT ck_arena_admin_permission CHECK (
        permission IN ('PROBLEM_REVIEW', 'CONTEST_MANAGEMENT', 'MODERATION')
    )
);

CREATE TABLE arena_audit_record (
    id UUID PRIMARY KEY,
    actor_account_id UUID NOT NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(100) NOT NULL,
    target_id VARCHAR(128) NOT NULL,
    reason VARCHAR(1000) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_arena_audit_record_actor
        FOREIGN KEY (actor_account_id) REFERENCES arena_account (id) ON DELETE RESTRICT
);

CREATE INDEX ix_arena_audit_record_actor_time
    ON arena_audit_record (actor_account_id, occurred_at);
CREATE INDEX ix_arena_audit_record_target_time
    ON arena_audit_record (target_type, target_id, occurred_at);
