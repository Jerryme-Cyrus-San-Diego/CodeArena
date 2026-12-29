CREATE TABLE arena_account (
    id UUID PRIMARY KEY,
    username VARCHAR(32) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    role VARCHAR(16) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_arena_account_username UNIQUE (username),
    CONSTRAINT uk_arena_account_email UNIQUE (email),
    CONSTRAINT ck_arena_account_role CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE password_reset_token (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_password_reset_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_password_reset_token_account
        FOREIGN KEY (account_id) REFERENCES arena_account (id) ON DELETE CASCADE
);

CREATE INDEX ix_password_reset_token_account_id ON password_reset_token (account_id);
