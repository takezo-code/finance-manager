CREATE TABLE categories (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(60) NOT NULL,
    type        VARCHAR(10) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Two categories of the same type cannot share a name (case-insensitive).
CREATE UNIQUE INDEX uk_categories_name_type ON categories (LOWER(name), type);
