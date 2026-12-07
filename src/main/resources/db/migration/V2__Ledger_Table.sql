CREATE TABLE ledger_entries (
    id          BIGSERIAL   PRIMARY KEY,
    payment_id  UUID        NOT NULL REFERENCES payments (id),
    account_id  BIGINT      NOT NULL REFERENCES accounts (id),
    amount      BIGINT      NOT NULL,
    entry_type  VARCHAR(10) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT check_if_ledger_amount_is_positive CHECK (amount > 0),
    CONSTRAINT check_ledger_entry_type CHECK (entry_type IN ('DEBIT', 'CREDIT'))
);
CREATE INDEX idx_ledger_entries_payment_id ON ledger_entries (payment_id);
CREATE INDEX idx_ledger_entries_account_id ON ledger_entries (account_id);