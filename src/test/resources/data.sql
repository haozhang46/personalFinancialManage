INSERT INTO user_account (id, email, password_hash, display_name)
SELECT 1, 'test@example.com', 'hash', 'Test User'
WHERE NOT EXISTS (SELECT 1 FROM user_account WHERE id = 1);
