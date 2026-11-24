-- Sample data: the app starts with a few accounts for anyone who clones the project.
INSERT INTO accounts (name, type, initial_balance) VALUES
    ('Main Checking',  'CHECKING', 2500.00),
    ('Emergency Fund', 'SAVINGS', 10000.00),
    ('Wallet',         'WALLET',    150.00);
