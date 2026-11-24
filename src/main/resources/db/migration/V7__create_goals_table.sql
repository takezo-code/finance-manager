CREATE TABLE goals (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           VARCHAR(60)    NOT NULL,
    target_amount  NUMERIC(19, 2) NOT NULL CHECK (target_amount > 0),
    deadline       DATE           NOT NULL,
    -- The goal tracks the balance of this account (see ADR 006).
    account_id     BIGINT         NOT NULL REFERENCES accounts (id),
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_goals_account_id ON goals (account_id);
