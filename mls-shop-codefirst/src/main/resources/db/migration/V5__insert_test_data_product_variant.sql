-- V5 : données de test pour product_variant
-- Chaque variante est rattachée à son produit par la référence (sku), plus stable que l'identifiant.

INSERT INTO product_variant (product_id, size, color, stock)
SELECT p.id, v.size, v.color, v.stock
FROM (VALUES
          ('PRD-0001', 'S',  'White', 25),
          ('PRD-0001', 'M',  'White', 40),
          ('PRD-0001', 'M',  'Black', 35),
          ('PRD-0003', '30', 'Blue',  10),
          ('PRD-0003', '32', 'Blue',  14),
          ('PRD-0005', 'M',  'Green',  6),
          ('PRD-0005', 'L',  'Green',  9),
          ('PRD-0005', 'L',  'Black',  0),
          ('PRD-0007', 'S',  'Red',   10),
          ('PRD-0007', 'M',  'Red',   12),
          ('PRD-0009', '40', 'White', 12),
          ('PRD-0009', '42', 'White', 15)
     ) AS v(sku, size, color, stock)
         JOIN product p ON p.sku = v.sku
ORDER BY v.sku, v.size, v.color;