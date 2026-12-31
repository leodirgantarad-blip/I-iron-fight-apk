CREATE TABLE accounts (
    id              UUID PRIMARY KEY,
    username        VARCHAR(24) NOT NULL UNIQUE,
    username_lower  VARCHAR(24) NOT NULL UNIQUE,
    password_hash   TEXT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_login_at   TIMESTAMPTZ NULL,
    CONSTRAINT accounts_username_lower_ck CHECK (username_lower = lower(username))
);

CREATE TABLE refresh_tokens (
    id          UUID PRIMARY KEY,
    account_id  UUID NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    token_hash  VARCHAR(64) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked_at  TIMESTAMPTZ NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_tokens_account_id ON refresh_tokens(account_id);

CREATE TABLE account_bans (
    account_id  UUID PRIMARY KEY REFERENCES accounts(id) ON DELETE CASCADE,
    reason      TEXT NOT NULL,
    expires_at  TIMESTAMPTZ NULL
);
