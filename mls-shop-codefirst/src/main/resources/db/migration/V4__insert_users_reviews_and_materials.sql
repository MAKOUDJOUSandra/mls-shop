-- V4 : données de test pour users, review, et valeurs de material

-- 1) Des utilisateurs (les mots de passe sont des valeurs factices)
INSERT INTO users (last_name, first_name, email, password_hash, phone, role) VALUES
                                                                                 ('Martin',  'Claire', 'admin@mlsshop.test',       'hash_placeholder_admin', '+33600000001', 'ADMIN'),
                                                                                 ('Dupont',  'Lucas',  'lucas.dupont@example.com', 'hash_placeholder_1',     '+33600000002', 'CUSTOMER'),
                                                                                 ('Popescu', 'Ana',    'ana.popescu@example.com',  'hash_placeholder_2',     '+40700000003', 'CUSTOMER');

-- 2) Des avis : ils référencent un produit et un utilisateur existants
INSERT INTO review (product_id, user_id, rating, content)
SELECT p.id, u.id, v.rating, v.content
FROM (VALUES
          (1, 'Classic Cotton T-Shirt',   'lucas.dupont@example.com', 5, 'Very soft cotton, fits perfectly.'),
          (2, 'White Leather Sneakers',   'lucas.dupont@example.com', 4, 'Comfortable, but the white gets dirty quickly.'),
          (3, 'Floral Summer Dress',      'ana.popescu@example.com',  5, 'Beautiful dress, great for summer.'),
          (4, 'Little Black Dress',       'ana.popescu@example.com',  4, 'Elegant, slightly long.')
     ) AS v(n, product_name, email, rating, content)
         JOIN product p ON p.name = v.product_name
         JOIN users u   ON u.email = v.email
ORDER BY v.n;

-- 3) La nouvelle propriété material est remplie pour une partie des produits
UPDATE product SET material = CASE
                                  WHEN name IN ('Classic Cotton T-Shirt', 'Oversized Graphic T-Shirt')           THEN 'Cotton'
                                  WHEN name IN ('Slim Fit Jeans', 'High-Waist Mom Jeans', 'Denim Jacket')        THEN 'Denim'
                                  WHEN name = 'White Leather Sneakers'                                           THEN 'Leather'
                                  WHEN name = 'Water-Resistant Windbreaker'                                      THEN 'Polyester'
                                  ELSE material
    END;