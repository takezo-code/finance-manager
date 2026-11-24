CREATE TABLE transactions (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    description  VARCHAR(120)   NOT NULL,
    -- Always positive. Whether it is income or expense comes from the category (see ADR 004).
    amount       NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    -- The day the money moved (business date), not when the row was created.
    occurred_on  DATE           NOT NULL,
    -- Foreign keys: the database itself refuses a transaction pointing to a missing
    -- account/category, and refuses deleting an account/category still in use.
    account_id   BIGINT         NOT NULL REFERENCES accounts (id),
    category_id  BIGINT         NOT NULL REFERENCES categories (id),
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT now()
);

-- Postgres does not index foreign keys automatically. These speed up the filters
-- (by account, by category, by period) and the balance calculation.
CREATE INDEX idx_transactions_account_id  ON transactions (account_id);
CREATE INDEX idx_transactions_category_id ON transactions (category_id);
CREATE INDEX idx_transactions_occurred_on ON transactions (occurred_on);
