-- V2 : données de test pour category et product

-- 1) Les catégories d'abord : les produits y font référence par une clé étrangère
INSERT INTO category (name, description) VALUES
                                             ('T-Shirts', 'Casual t-shirts for every day'),
                                             ('Jeans',    'Denim trousers in various cuts'),
                                             ('Jackets',  'Light and warm outerwear'),
                                             ('Dresses',  'Dresses for all occasions'),
                                             ('Sneakers', 'Sport and lifestyle shoes');

-- 2) Les produits ensuite, en retrouvant l'identifiant de leur catégorie par son nom
INSERT INTO product (category_id, name, description, price, brand, image_url)
SELECT c.id, v.name, v.description, v.price, v.brand, v.image_url
FROM (VALUES
          (1,  'T-Shirts', 'Classic Cotton T-Shirt',      'Soft 100% cotton crew-neck t-shirt', 19.90, 'Urban Basics', '/images/classic-tshirt.jpg'),
          (2,  'T-Shirts', 'Oversized Graphic T-Shirt',   'Relaxed fit with a printed graphic', 24.90, 'Urban Basics', '/images/graphic-tshirt.jpg'),
          (3,  'Jeans',    'Slim Fit Jeans',              'Stretch denim, slim cut',            59.90, 'DenimCo',      '/images/slim-jeans.jpg'),
          (4,  'Jeans',    'High-Waist Mom Jeans',        'High-waist, straight leg',           64.90, 'DenimCo',      '/images/mom-jeans.jpg'),
          (5,  'Jackets',  'Water-Resistant Windbreaker', 'Lightweight jacket with a hood',     79.90, 'NorthPeak',    '/images/windbreaker.jpg'),
          (6,  'Jackets',  'Denim Jacket',                'Classic denim jacket',               69.90, 'DenimCo',      '/images/denim-jacket.jpg'),
          (7,  'Dresses',  'Floral Summer Dress',         'Light dress with a floral pattern',  49.90, 'Bloom',        '/images/floral-dress.jpg'),
          (8,  'Dresses',  'Little Black Dress',          'Elegant knee-length dress',          74.90, 'Bloom',        '/images/black-dress.jpg'),
          (9,  'Sneakers', 'White Leather Sneakers',      'Minimalist leather sneakers',        89.90, 'StepOne',      '/images/white-sneakers.jpg'),
          (10, 'Sneakers', 'Running Sneakers',            'Cushioned sneakers for running',     99.90, 'StepOne',      '/images/running-sneakers.jpg')
     ) AS v(n, category_name, name, description, price, brand, image_url)
         JOIN category c ON c.name = v.category_name
ORDER BY v.n;