-- Sample data: goals in different situations (in progress, completed, overdue).
-- Note: the status is calculated against today's date, so it changes as time passes.
INSERT INTO goals (name, target_amount, deadline, account_id)
SELECT v.name, v.target_amount, v.deadline, a.id
FROM (VALUES
    ('Emergency reserve', 15000.00, DATE '2027-06-30', 'Emergency Fund'),
    ('Trip to Japan',     12000.00, DATE '2027-12-31', 'Main Checking'),
    ('Pocket money',         30.00, DATE '2026-12-31', 'Wallet'),
    ('New car',          50000.00, DATE '2026-09-30', 'Main Checking')
) AS v (name, target_amount, deadline, account)
JOIN accounts a ON a.name = v.account;
