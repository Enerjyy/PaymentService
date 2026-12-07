CREATE TABLE accounts (
    id          BIGSERIAL   PRIMARY KEY,
    currency    VARCHAR(3)  NOT NULL,
    balance     BIGINT      NOT NULL DEFAULT 0,
    status      VARCHAR(15) NOT NULL DEFAULT 'ACTIVE',
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT check_if_balance_is_negative CHECK (balance >= 0),
    CONSTRAINT check_accounts_status CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED'))
);
CREATE TABLE payments (
    id              UUID        PRIMARY KEY,
    idempotency_key VARCHAR(128) NOT NULL,
    source_account_id BIGINT     NOT NULL REFERENCES accounts (id),
    target_account_id BIGINT     NOT NULL REFERENCES accounts (id),
    amount          BIGINT       NOT NULL,
    currency        VARCHAR(3)   NOT NULL,
    status          VARCHAR(20)  NOT NULL,
    request_hash    VARCHAR(64),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT check_if_amount_is_positive CHECK (amount > 0),
    CONSTRAINT check_if_accounts_are_different CHECK (source_account_id <> target_account_id),
    CONSTRAINT check_payments_status CHECK (status IN ('PENDING', 'SUCCEEDED', 'FAILED'))
);
CREATE UNIQUE INDEX unique_idempotency_key ON payments (idempotency_key);
CREATE INDEX idx_payments_source_account_id ON payments (source_account_id);
CREATE INDEX idx_payments_target_account_id ON payments (target_account_id);