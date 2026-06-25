-- Customer profiles
INSERT INTO customer_profiles (customer_id, document, name, segment, usual_country, average_transaction_amount, risk_level, created_at, updated_at)
VALUES ('CUS-LOW-001', '12345678900', 'Joao Silva', 'PF', 'BR', 300.00, 'LOW', NOW(), NOW());

INSERT INTO customer_profiles (customer_id, document, name, segment, usual_country, average_transaction_amount, risk_level, created_at, updated_at)
VALUES ('CUS-MED-001', '98765432100', 'Maria Souza', 'PF', 'BR', 800.00, 'MEDIUM', NOW(), NOW());

INSERT INTO customer_profiles (customer_id, document, name, segment, usual_country, average_transaction_amount, risk_level, created_at, updated_at)
VALUES ('CUS-HIGH-001', '45678912300', 'Carlos Pereira', 'PJ', 'BR', 1200.00, 'HIGH', NOW(), NOW());

-- Known devices
INSERT INTO known_devices (customer_id, device_id, first_seen_at, last_seen_at, trusted)
VALUES ('CUS-LOW-001', 'DEVICE-LOW-001', DATEADD('DAY', -30, NOW()), DATEADD('DAY', -1, NOW()), true);

INSERT INTO known_devices (customer_id, device_id, first_seen_at, last_seen_at, trusted)
VALUES ('CUS-MED-001', 'DEVICE-MED-001', DATEADD('DAY', -15, NOW()), DATEADD('DAY', -2, NOW()), true);

INSERT INTO known_devices (customer_id, device_id, first_seen_at, last_seen_at, trusted)
VALUES ('CUS-HIGH-001', 'DEVICE-HIGH-001', DATEADD('DAY', -10, NOW()), DATEADD('DAY', -1, NOW()), true);

-- Merchant blacklist
INSERT INTO merchant_blacklist (merchant_name, reason, active, created_at)
VALUES ('Suspicious Store', 'Reported for chargeback fraud', true, NOW());

INSERT INTO merchant_blacklist (merchant_name, reason, active, created_at)
VALUES ('Fraudulent Market', 'Known fraudulent merchant', true, NOW());

INSERT INTO merchant_blacklist (merchant_name, reason, active, created_at)
VALUES ('Blacklisted Merchant', 'Flagged by regulatory authority', true, NOW());
