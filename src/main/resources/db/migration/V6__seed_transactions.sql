-- Sample data: two months of transactions so the app (and the future report) has something to show.
-- Accounts and categories are looked up by name, so this does not depend on generated ids.
INSERT INTO transactions (description, amount, occurred_on, account_id, category_id)
SELECT v.description, v.amount, v.occurred_on, a.id, c.id
FROM (VALUES
    ('October salary',        6000.00, DATE '2026-10-05', 'Main Checking', 'Salary'),
    ('Rent',                  2200.00, DATE '2026-10-08', 'Main Checking', 'Housing'),
    ('Supermarket',            612.35, DATE '2026-10-12', 'Main Checking', 'Groceries'),
    ('Bus pass',               180.00, DATE '2026-10-01', 'Main Checking', 'Transportation'),
    ('Cinema',                  64.00, DATE '2026-10-18', 'Wallet',        'Entertainment'),
    ('Pharmacy',                89.90, DATE '2026-10-22', 'Main Checking', 'Health'),
    ('Website for a client',  1500.00, DATE '2026-10-27', 'Main Checking', 'Freelance'),
    ('November salary',       6000.00, DATE '2026-11-05', 'Main Checking', 'Salary'),
    ('Rent',                  2200.00, DATE '2026-11-08', 'Main Checking', 'Housing'),
    ('Supermarket',            548.10, DATE '2026-11-10', 'Main Checking', 'Groceries'),
    ('Street market',           45.90, DATE '2026-11-14', 'Wallet',        'Groceries'),
    ('Bus pass',               180.00, DATE '2026-11-01', 'Main Checking', 'Transportation'),
    ('Concert tickets',        240.00, DATE '2026-11-16', 'Main Checking', 'Entertainment')
) AS v (description, amount, occurred_on, account, category)
JOIN accounts   a ON a.name = v.account
JOIN categories c ON c.name = v.category;
