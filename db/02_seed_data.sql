-- Canvas & Care - test data

USE canvascare;

-- Users
-- Passwords are SHA-256 hashes:
--   admin    / admin123    -> 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
--   operator / op123       -> b9f06f4b09f86bf3568df2ff3f72d3aef0aff5fc66ad17a31d137de2c8d3e4eb
--   auditor  / audit123    -> 04ec6d6cf52a8f2eb46c14db20ebab5d80ca6cf91d65b1928d8836a86c3b6abe
--   maria    / op123       -> (same hash as operator)
--   jose     / op123       -> (same hash, but inactive)
INSERT INTO users (username, email, password_hash, role, active) VALUES
('admin',    'admin@canvascare.com',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN',    TRUE),
('operator', 'operator@canvascare.com', 'b9f06f4b09f86bf3568df2ff3f72d3aef0aff5fc66ad17a31d137de2c8d3e4eb', 'OPERATOR', TRUE),
('auditor',  'auditor@canvascare.com',  '04ec6d6cf52a8f2eb46c14db20ebab5d80ca6cf91d65b1928d8836a86c3b6abe', 'AUDITOR',  TRUE),
('maria',    'maria@canvascare.com',    'b9f06f4b09f86bf3568df2ff3f72d3aef0aff5fc66ad17a31d137de2c8d3e4eb', 'OPERATOR', TRUE),
('jose',     'jose@canvascare.com',     'b9f06f4b09f86bf3568df2ff3f72d3aef0aff5fc66ad17a31d137de2c8d3e4eb', 'OPERATOR', FALSE);

-- Categories (8 product groups)
INSERT INTO categories (name, description) VALUES
('Vitamins',       'Vitamins and basic supplements'),
('Proteins',       'Protein powders, bars and amino acids'),
('Sea moss',       'Sea moss based products'),
('Skin care',      'Skin care related supplements'),
('Energy & focus', 'Energy boosters and nootropics'),
('Sleep',          'Sleep aids and relaxation supplements'),
('Joint support',  'Joint and bone health products'),
('Detox',          'Cleanse and detox blends');

-- Products (14 SKUs)
INSERT INTO products (sku, name, asin_amazon, category_id, min_stock, critical) VALUES
('SM-WF-V1',    'Sea Moss Capsules 90ct',     'B0DBVMG6DZ', 3, 100, TRUE),
('SM-WF-V2',    'Sea Moss Gummies 60ct',      'B0DBVQKP2J', 3, 80,  TRUE),
('CC-CRE-20',   'Creatine Gummies 20',        'B0D547TGDG', 5, 50,  FALSE),
('CC-ASH-30',   'Ashwagandha 30 caps',        'B0DJ37SGSG', 6, 60,  FALSE),
('SM-WF-V3',    'Sea Moss Drops 30ml',        'B0DBVPCRY1', 3, 50,  TRUE),
('SM-WF-V4',    'Sea Moss Powder 250g',       'B0DY4Z6BN1', 3, 40,  FALSE),
('CC-WHY-VAN',  'Whey Protein Vanilla 1kg',   'B0E1A2B3CD', 2, 30,  TRUE),
('CC-WHY-CHO',  'Whey Protein Chocolate 1kg', 'B0E1A2B3DE', 2, 30,  FALSE),
('CC-BCAA-60',  'BCAA Capsules 60ct',         'B0F2C3D4EF', 2, 40,  FALSE),
('CC-MV-90',    'Multivitamin 90ct',          'B0G3D4E5FG', 1, 60,  FALSE),
('CC-D3-5K',    'Vitamin D3 5000IU 120ct',    'B0H4E5F6GH', 1, 50,  TRUE),
('CC-MG-90',    'Magnesium Glycinate 90ct',   'B0I5F6G7HI', 1, 70,  TRUE),
('CC-GLY-60',   'Glycine 60ct',               'B0J6G7H8IJ', 6, 30,  FALSE),
('CC-LTH-60',   'L-Theanine 60ct',            'B0K7H8I9JK', 5, 40,  FALSE);

-- Certifications
INSERT INTO certifications (name, issuing_authority, valid_from, valid_to, restriction_type) VALUES
('FDA-OK',  'FDA',     '2025-01-01', '2027-12-31', 'WARNING'),
('GMP',     'NSF',     '2025-06-01', '2026-09-01', 'BLOCK'),
('Vegan',   'V-Label', '2024-01-01', '2027-01-01', 'WARNING'),
('Halal',   'IFANCA',  '2025-03-15', '2027-03-15', 'BLOCK');

-- Product <-> Certification (many to many)
INSERT INTO product_certifications (product_id, certification_id) VALUES
(1, 1), (1, 3),   -- Sea Moss Capsules: FDA + Vegan
(2, 1), (2, 3),   -- Sea Moss Gummies:  FDA + Vegan
(5, 1), (5, 3),   -- Sea Moss Drops:    FDA + Vegan
(6, 1), (6, 3),   -- Sea Moss Powder:   FDA + Vegan
(7, 2),           -- Whey Protein V:    GMP
(8, 2),           -- Whey Protein C:    GMP
(10, 1),          -- Multivitamin:      FDA
(11, 1),          -- Vitamin D3:        FDA
(12, 1), (12, 4); -- Magnesium:         FDA + Halal

-- Prep stock (warehouse on hand)
INSERT INTO prep_stock (product_id, quantity) VALUES
(1,  320),
(2,  150),
(3, 1646),
(4, 1390),
(5,  200),
(6,   60),
(7,   80),
(8,  120),
(9,  340),
(10, 220),
(11, 180),
(12, 145),
(13,  90),
(14, 110);

-- Amazon stock (FBA + FBM)
INSERT INTO amazon_stock (product_id, fba_qty, fbm_qty) VALUES
(1,   45,  0),
(2,   30,  5),
(3,  200,  0),
(4,  380,  0),
(5,   85, 10),
(6,   20,  0),
(7,   35,  0),
(8,   50,  5),
(9,  110,  0),
(10,  95,  0),
(11,  28,  2),
(12,  18,  0),
(13,  40,  0),
(14,  55,  0);

-- Purchase orders (5 supplier orders in different statuses)
INSERT INTO purchase_orders (supplier, order_date, expected_date, status) VALUES
('MZLTV Inc',           '2026-04-01', '2026-05-15', 'SHIPPED'),    -- id=1
('Nutra Labs',          '2026-03-15', '2026-04-20', 'CLOSED'),     -- id=2
('Premium Supplements', '2026-04-20', '2026-05-30', 'SHIPPED'),    -- id=3
('Quick Source',        '2026-06-01', '2026-07-10', 'CREATED'),    -- id=4
('BulkVitamins LLC',    '2026-02-10', '2026-03-15', 'CLOSED');     -- id=5

-- Order lines (12 lines across 5 orders)
INSERT INTO order_lines (purchase_order_id, product_id, ordered_qty, shipped_qty, received_qty) VALUES
-- Order 1: MZLTV (SHIPPED, partial received)
(1, 1,  500, 500, 320),
(1, 4,  800, 800, 700),
-- Order 2: Nutra Labs (CLOSED, fully received)
(2, 5,  300, 300, 300),
(2, 6,  200, 200, 200),
(2, 7,  150, 150, 150),
-- Order 3: Premium Supplements (SHIPPED, partial received)
(3, 8,  400, 400, 200),
(3, 9,  500, 500, 340),
(3, 10, 300, 300, 220),
-- Order 4: Quick Source (CREATED, nothing shipped yet)
(4, 11, 250,   0,   0),
(4, 12, 200,   0,   0),
-- Order 5: BulkVitamins LLC (CLOSED, fully received, historical)
(5, 13, 180, 180, 180),
(5, 14, 220, 220, 220);

-- Receipts (deliveries logged into the warehouse).
-- Multiple receipts per line represent partial deliveries.
INSERT INTO receipts (order_line_id, user_id, receipt_date, qty) VALUES
-- Order line 1 (SM-WF-V1) - 320 received in two batches
(1,  2, '2026-05-10', 200),
(1,  4, '2026-05-18', 120),
-- Order line 2 (CC-ASH-30) - 700 received in two batches
(2,  2, '2026-05-12', 400),
(2,  2, '2026-05-20', 300),
-- Order 2 lines (fully received)
(3,  4, '2026-04-12', 300),
(4,  2, '2026-04-15', 200),
(5,  4, '2026-04-18', 150),
-- Order 3 lines (partial)
(6,  2, '2026-05-20', 200),
(7,  4, '2026-05-25', 200),
(7,  4, '2026-05-28', 140),
(8,  2, '2026-05-27', 220),
-- Order 5 lines (historical, full)
(11, 2, '2026-03-08', 180),
(12, 4, '2026-03-10', 220);

-- Alerts (mix of open and addressed, historical and recent)
INSERT INTO alerts (product_id, alert_date, reason, consolidated_stock, addressed) VALUES
(2,  '2026-06-01 09:15:00', 'LOW_STOCK',    185, FALSE),
(7,  '2026-06-08 14:20:00', 'LOW_STOCK',    115, FALSE),
(11, '2026-06-10 08:00:00', 'LOW_STOCK',    210, FALSE),
(12, '2026-06-12 11:45:00', 'LOW_STOCK',    163, FALSE),
(1,  '2026-05-15 11:30:00', 'LOW_STOCK',    120, TRUE),
(4,  '2026-04-22 13:00:00', 'LOW_STOCK',     85, TRUE),
(7,  '2026-04-05 09:30:00', 'CERT_EXPIRING', 95, TRUE);

-- Sales reports + lines (two months of Amazon sales)
INSERT INTO sales_reports (user_id, period_from, period_to, channel, generated_at) VALUES
(1, '2026-04-01', '2026-04-30', 'FBA', '2026-05-02 10:00:00'),    -- id=1
(1, '2026-05-01', '2026-05-31', 'FBA', '2026-06-02 10:00:00');    -- id=2

INSERT INTO sales_report_lines (sales_report_id, product_id, sold_qty, revenue, currency, returns) VALUES
-- April 2026
(1, 1,  340, 6800.00, 'USD',  8),
(1, 2,  180, 3600.00, 'USD',  5),
(1, 3,   95, 2375.00, 'USD',  2),
(1, 4,  250, 4500.00, 'USD',  4),
(1, 7,   80, 2400.00, 'USD',  3),
(1, 10, 130, 2600.00, 'USD',  4),
-- May 2026
(2, 1,  410, 8200.00, 'USD', 12),
(2, 2,  220, 4400.00, 'USD',  6),
(2, 5,   88, 2200.00, 'USD',  3),
(2, 7,  110, 3300.00, 'USD',  4),
(2, 11, 195, 3900.00, 'USD',  5),
(2, 12, 130, 2925.00, 'USD',  3),
(2, 14,  60, 1800.00, 'USD',  2);

-- Audit log (some operations logged through time)
INSERT INTO audit_log (user_id, log_date, entity, action, details) VALUES
(1, '2026-04-01 09:00:00', 'product',         'CREATE', 'Created SM-WF-V1'),
(1, '2026-04-01 09:05:00', 'product',         'CREATE', 'Created SM-WF-V2'),
(2, '2026-04-15 11:30:00', 'purchase_order',  'CREATE', 'Order #3 to Premium Supplements'),
(2, '2026-04-15 11:32:00', 'order_line',      'CREATE', 'Line for SKU CC-WHY-CHO qty 400'),
(2, '2026-05-20 14:15:00', 'receipt',         'CREATE', 'Received 200 of CC-WHY-CHO'),
(4, '2026-05-22 09:45:00', 'amazon_stock',    'UPDATE', 'Imported daily Amazon FBA snapshot'),
(1, '2026-05-25 08:45:00', 'product',         'UPDATE', 'Changed min_stock of CC-D3-5K to 50'),
(1, '2026-06-01 09:15:00', 'alert',           'CREATE', 'Low stock alert for SM-WF-V2'),
(2, '2026-06-05 16:00:00', 'purchase_order',  'UPDATE', 'Marked order #2 as CLOSED'),
(4, '2026-06-10 16:00:00', 'amazon_stock',    'UPDATE', 'Imported daily Amazon FBA snapshot');
