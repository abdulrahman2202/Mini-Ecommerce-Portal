-- Run these in phpMyAdmin (XAMPP) -> SQL tab
CREATE DATABASE IF NOT EXISTS ecommerce_app;
USE ecommerce_app;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(100) UNIQUE NOT NULL,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(10) NOT NULL DEFAULT 'CUSTOMER'
);

CREATE TABLE IF NOT EXISTS products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  description VARCHAR(255),
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  product_id INT NOT NULL,
  qty INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

INSERT INTO users(name, email, password, role) VALUES ('Admin', 'admin@shop.com', 'admin123', 'ADMIN')
ON DUPLICATE KEY UPDATE email=email;

INSERT INTO users(name, email, password, role) VALUES
('Alice', 'alice@shop.com', 'alice123', 'CUSTOMER'),
('Bob', 'bob@shop.com', 'bob123', 'CUSTOMER')
ON DUPLICATE KEY UPDATE email=email;

INSERT INTO products(name, description, price, stock) VALUES
('USB Keyboard', 'Compact USB keyboard', 799.00, 20),
('Wireless Mouse', '2.4 GHz optical mouse', 599.00, 35),
('32GB Pendrive', 'USB 3.0 pendrive', 499.00, 50),
('Laptop Stand', 'Aluminum cooling stand', 1299.00, 15)
ON DUPLICATE KEY UPDATE name=name;
