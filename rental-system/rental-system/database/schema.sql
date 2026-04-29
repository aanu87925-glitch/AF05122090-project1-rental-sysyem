-- =====================================================================
-- Vehicle Rental System - MySQL Schema
-- Run once before starting the Java application:
--     mysql -u root -p < schema.sql
-- =====================================================================

DROP DATABASE IF EXISTS rental_db;
CREATE DATABASE rental_db;
USE rental_db;

-- ---------------------------------------------------------------------
-- Customer
-- ---------------------------------------------------------------------
CREATE TABLE customer (
    customer_id  INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(80)  NOT NULL,
    phone        VARCHAR(15)  NOT NULL UNIQUE,
    license_no   VARCHAR(30)  NOT NULL UNIQUE,
    email        VARCHAR(100),
    address      VARCHAR(200)
);

-- ---------------------------------------------------------------------
-- Vehicle
-- ---------------------------------------------------------------------
CREATE TABLE vehicle (
    vehicle_id    INT AUTO_INCREMENT PRIMARY KEY,
    model         VARCHAR(60) NOT NULL,
    type          VARCHAR(30) NOT NULL,                -- CAR / BIKE / SUV / TRUCK ...
    reg_number    VARCHAR(20) NOT NULL UNIQUE,
    price_per_day DECIMAL(10,2) NOT NULL CHECK (price_per_day > 0),
    status        ENUM('AVAILABLE','RENTED','MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE'
);

-- ---------------------------------------------------------------------
-- Rental
-- ---------------------------------------------------------------------
CREATE TABLE rental (
    rental_id    INT AUTO_INCREMENT PRIMARY KEY,
    customer_id  INT NOT NULL,
    vehicle_id   INT NOT NULL,
    start_date   DATE NOT NULL,
    end_date     DATE NOT NULL,                         -- planned end date
    return_date  DATE,                                  -- actual return date (NULL while open)
    total_cost   DECIMAL(10,2),                         -- filled on return
    status       ENUM('ACTIVE','RETURNED','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE CASCADE,
    FOREIGN KEY (vehicle_id)  REFERENCES vehicle(vehicle_id)   ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Sample data
-- ---------------------------------------------------------------------
INSERT INTO vehicle (model, type, reg_number, price_per_day, status) VALUES
    ('Maruti Swift',     'CAR',   'KA01AB1234', 1500.00, 'AVAILABLE'),
    ('Hyundai Creta',    'SUV',   'KA02CD5678', 2500.00, 'AVAILABLE'),
    ('Royal Enfield 350','BIKE',  'KA03EF9012',  600.00, 'AVAILABLE'),
    ('Toyota Innova',    'SUV',   'KA04GH3456', 3200.00, 'AVAILABLE'),
    ('Tata Ace',         'TRUCK', 'KA05IJ7890', 1800.00, 'MAINTENANCE'),
    ('Honda Activa',     'BIKE',  'KA06KL2345',  400.00, 'AVAILABLE');

INSERT INTO customer (name, phone, license_no, email, address) VALUES
    ('Aarav Sharma',  '9876500001', 'DL-KA-2020-001', 'aarav@mail.com',  'Bengaluru'),
    ('Diya Patel',    '9876500002', 'DL-KA-2021-002', 'diya@mail.com',   'Mysuru'),
    ('Rohan Mehta',   '9876500003', 'DL-KA-2019-003', 'rohan@mail.com',  'Mangaluru');
