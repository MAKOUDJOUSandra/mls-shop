-- V7 : six règles de rabais de test

INSERT INTO discount
(name, description, code, discount_percent, scope, category_id, product_id,
 min_quantity, min_order_amount, start_date, end_date, usage_limit, one_per_customer, is_active)
VALUES
    ('Welcome 10%',        '10% off the whole order, once per customer',     'WELCOME10', 10, 'ORDER',
     NULL, NULL, 1, 0,   '2026-01-01', NULL,         NULL, TRUE,  TRUE),
    ('3 T-Shirts = -15%',  '15% off the T-shirts when buying at least 3',    NULL,        15, 'CATEGORY',
     (SELECT id FROM category WHERE name = 'T-Shirts'), NULL, 3, 0,   '2026-01-01', NULL, NULL, FALSE, TRUE),
    ('Spend 150, save 5%', '5% off the orders of 150 or more',              NULL,         5, 'ORDER',
     NULL, NULL, 1, 150, '2026-01-01', NULL,         NULL, FALSE, TRUE),
    ('Winter sneakers',    '20% off the white leather sneakers',            'SNEAK20',   20, 'PRODUCT',
     NULL, (SELECT id FROM product WHERE sku = 'PRD-0009'), 1, 0,   '2026-12-01', '2027-03-31', 100, FALSE, TRUE),
    ('Summer sale 2026',   '25% off everything (expired)',                  'SUMMER25',  25, 'ORDER',
     NULL, NULL, 1, 0,   '2026-06-01', '2026-08-31', NULL, FALSE, FALSE),
    ('Jeans duo',          '10% off the jeans when buying at least 2',      NULL,        10, 'CATEGORY',
     (SELECT id FROM category WHERE name = 'Jeans'), NULL, 2, 0,   '2026-01-01', NULL, NULL, FALSE, TRUE);