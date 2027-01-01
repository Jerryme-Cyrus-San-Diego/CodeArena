CREATE TABLE arena_user_profile (
    account_id UUID PRIMARY KEY,
    display_name VARCHAR(50) NOT NULL,
    bio VARCHAR(500) NOT NULL DEFAULT '',
    predefined_image_key VARCHAR(24) NOT NULL DEFAULT 'default',
    CONSTRAINT fk_arena_user_profile_account
        FOREIGN KEY (account_id) REFERENCES arena_account (id) ON DELETE CASCADE,
    CONSTRAINT ck_arena_user_profile_image_key CHECK (
        predefined_image_key IN ('default', 'algorithm', 'brackets', 'binary', 'terminal')
    )
);
