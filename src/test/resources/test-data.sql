INSERT INTO customers (full_name, email) VALUES ('Test Customer', 'test@example.com');
INSERT INTO recipients (customer_id, full_name) VALUES (1, 'Test Recipient');
INSERT INTO transfers (customer_id, recipient_id, amount, fee, total, status, created_at)
VALUES (1, 1, 100.00, 3.00, 103.00, 'PENDING', CURRENT_TIMESTAMP);