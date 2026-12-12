CREATE DATABASE IF NOT EXISTS CoffeeShop;
USE CoffeeShop;

DROP TABLE IF EXISTS OrderItems;
DROP TABLE IF EXISTS Orders;
DROP TABLE IF EXISTS Customers;
DROP TABLE IF EXISTS MenuItems;

CREATE TABLE MenuItems (
    menu_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(30) NOT NULL,
    price DECIMAL(10, 2) NOT NULL
);

CREATE TABLE Customers (
    customer_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    customer_type VARCHAR(30) NOT NULL
);

CREATE TABLE Orders (
    order_id VARCHAR(20) PRIMARY KEY,
    customer_id VARCHAR(50) NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_type VARCHAR(30) NOT NULL,
    discount_name VARCHAR(30) NOT NULL,
    discount_rate DECIMAL(5, 4) NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    discount_amount DECIMAL(12, 2) NOT NULL,
    total DECIMAL(12, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES Customers(customer_id) ON DELETE SET NULL
);

CREATE TABLE OrderItems (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(20) NOT NULL,
    menu_id VARCHAR(20) NULL,
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(30) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_menu
        FOREIGN KEY (menu_id) REFERENCES MenuItems(menu_id) ON DELETE SET NULL
);

INSERT INTO MenuItems (menu_id, name, category, price) VALUES
    ('C001', 'Morrow Aren Latte', 'Coffee', 26000.00),
    ('C002', 'Spanish Latte', 'Coffee', 30000.00),
    ('C003', 'Americano', 'Coffee', 20000.00),
    ('C004', 'Caffe Latte', 'Coffee', 26000.00),
    ('C005', 'Cappuccino', 'Coffee', 26000.00),
    ('C006', 'Caramel Macchiato', 'Coffee', 32000.00),
    ('C007', 'Coconut Aren Latte', 'Coffee', 30000.00),
    ('C008', 'Brown Sugar Oat Latte', 'Coffee', 32000.00),
    ('N001', 'Matcha Latte', 'Non-Coffee', 30000.00),
    ('N002', 'Strawberry Matcha', 'Non-Coffee', 35000.00),
    ('N003', 'Hojicha Oat Latte', 'Non-Coffee', 33000.00),
    ('N004', 'Sea Salt Chocolate', 'Non-Coffee', 32000.00),
    ('N005', 'Peach Jasmine Tea', 'Non-Coffee', 25000.00),
    ('N006', 'Strawberry Lemon Tea', 'Non-Coffee', 23000.00),
    ('N007', 'Mango Coconut Frappe', 'Non-Coffee', 33000.00),
    ('P001', 'Butter Croissant', 'Pastry', 22000.00),
    ('P002', 'Chocolate Danish', 'Pastry', 25000.00),
    ('P003', 'Cinnamon Roll', 'Pastry', 24000.00),
    ('P004', 'Banana Muffin', 'Pastry', 20000.00),
    ('P005', 'Cheese Bagel', 'Pastry', 26000.00);
