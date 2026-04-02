CREATE DATABASE IF NOT EXISTS canteen_db;
USE canteen_db;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS inventory (
    id INT PRIMARY KEY AUTO_INCREMENT,
    item_name VARCHAR(100) UNIQUE NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS transactions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(30) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    order_date DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS transaction_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    transaction_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_tx
        FOREIGN KEY (transaction_id) REFERENCES transactions(id),
    CONSTRAINT fk_item
        FOREIGN KEY (item_id) REFERENCES inventory(id)
);

INSERT INTO users (username, password)
VALUES ('staff1', 'pass123')
ON DUPLICATE KEY UPDATE password = VALUES(password);

INSERT INTO inventory (item_name, price, stock) VALUES
('Idli', 30.00, 50),
('Coffee', 20.00, 80),
('Sandwich', 45.00, 40),
('Dosa', 50.00, 60),
('Tea', 15.00, 100)
ON DUPLICATE KEY UPDATE
price = VALUES(price),
stock = VALUES(stock);
