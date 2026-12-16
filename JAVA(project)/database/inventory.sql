-- SQLite Table Creation Script for Inventory Management System

CREATE TABLE IF NOT EXISTS products (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    category TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    price REAL NOT NULL
);

-- Example CRUD Queries used in DatabaseHelper.java (with PreparedStatement):

-- 1. INSERT a record:
INSERT INTO products (name, category, quantity, price)
VALUES ('Wireless Mouse', 'Electronics', 25, 599.0);

-- 2. SELECT all records:
SELECT id, name, category, quantity, price FROM products ORDER BY id;

-- 3. SEARCH records by name or category:
SELECT id, name, category, quantity, price FROM products
WHERE name LIKE '%Mouse%' OR category LIKE '%Electronics%';

-- 4. UPDATE a record:
UPDATE products
SET name = 'Wireless Mouse', category = 'Electronics', quantity = 30, price = 550.0
WHERE id = 1;

-- 5. DELETE a record:
DELETE FROM products WHERE id = 1;
