CREATE TABLE accounts (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name             VARCHAR(60)    NOT NULL,
    type             VARCHAR(10)    NOT NULL CHECK (type IN ('CHECKING', 'SAVINGS', 'WALLET')),
    -- NUMERIC(19,2): exact decimal with 2 places. Never use FLOAT/REAL for money (see ADR 003).
    initial_balance  NUMERIC(19, 2) NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now()
);

-- Account names are unique (case-insensitive).
CREATE UNIQUE INDEX uk_accounts_name ON accounts (LOWER(name));
