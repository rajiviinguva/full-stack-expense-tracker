INSERT INTO categories (name, color_hex) SELECT * FROM (SELECT 'Groceries' AS name, '#2F6F4E' AS color_hex) AS tmp WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Groceries') LIMIT 1;
INSERT INTO categories (name, color_hex) SELECT * FROM (SELECT 'Rent' AS name, '#C1443C' AS color_hex) AS tmp WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Rent') LIMIT 1;
INSERT INTO categories (name, color_hex) SELECT * FROM (SELECT 'Transport' AS name, '#3B6E8F' AS color_hex) AS tmp WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Transport') LIMIT 1;
INSERT INTO categories (name, color_hex) SELECT * FROM (SELECT 'Entertainment' AS name, '#B08A3E' AS color_hex) AS tmp WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Entertainment') LIMIT 1;
INSERT INTO categories (name, color_hex) SELECT * FROM (SELECT 'Utilities' AS name, '#6B5B95' AS color_hex) AS tmp WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Utilities') LIMIT 1;
