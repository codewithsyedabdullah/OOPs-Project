-- Database creation
CREATE DATABASE IF NOT EXISTS car_rental_system;
USE car_rental_system;

-- 1. Loyalty Tier Table
CREATE TABLE IF NOT EXISTS LoyaltyTier (
    tier_id INT PRIMARY KEY AUTO_INCREMENT,
    tier_name VARCHAR(50) NOT NULL,
    discount_rate DECIMAL(5,2) NOT NULL,
    required_points INT NOT NULL
);

-- 2. Customer Table
CREATE TABLE IF NOT EXISTS Customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    driver_license_number VARCHAR(50) UNIQUE NOT NULL,
    loyalty_points INT DEFAULT 0,
    tier_id INT,
    FOREIGN KEY (tier_id) REFERENCES LoyaltyTier(tier_id)
);

-- 3. Location Table
CREATE TABLE IF NOT EXISTS Location (
    location_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100),
    zip_code VARCHAR(20)
);

-- 4. Vehicle Type Table
CREATE TABLE IF NOT EXISTS VehicleType (
    type_id INT PRIMARY KEY AUTO_INCREMENT,
    type_name VARCHAR(50) NOT NULL,
    daily_rate DECIMAL(10,2) NOT NULL
);

-- 5. Vehicle Table
CREATE TABLE IF NOT EXISTS Vehicle (
    vehicle_id INT PRIMARY KEY AUTO_INCREMENT,
    make VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    license_plate VARCHAR(20) UNIQUE NOT NULL,
    status ENUM('AVAILABLE', 'RENTED', 'MAINTENANCE') DEFAULT 'AVAILABLE',
    type_id INT,
    location_id INT,
    mileage INT NOT NULL,
    FOREIGN KEY (type_id) REFERENCES VehicleType(type_id),
    FOREIGN KEY (location_id) REFERENCES Location(location_id)
);

-- 6. Coupon Table
CREATE TABLE IF NOT EXISTS Coupon (
    coupon_id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) UNIQUE NOT NULL,
    discount_percentage DECIMAL(5,2) NOT NULL,
    valid_until DATE
);

-- 7. Rental Table
CREATE TABLE IF NOT EXISTS Rental (
    rental_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT,
    vehicle_id INT,
    pickup_date DATE NOT NULL,
    return_date DATE NOT NULL,
    actual_return_date DATE,
    total_cost DECIMAL(10,2),
    status ENUM('PENDING', 'ACTIVE', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    coupon_id INT,
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id),
    FOREIGN KEY (vehicle_id) REFERENCES Vehicle(vehicle_id),
    FOREIGN KEY (coupon_id) REFERENCES Coupon(coupon_id)
);

-- 8. Payment Table
CREATE TABLE IF NOT EXISTS Payment (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    rental_id INT,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    payment_method ENUM('CREDIT_CARD', 'DEBIT_CARD', 'CASH') NOT NULL,
    status ENUM('SUCCESS', 'FAILED', 'PENDING') DEFAULT 'SUCCESS',
    FOREIGN KEY (rental_id) REFERENCES Rental(rental_id)
);

-- 9. Review Table
CREATE TABLE IF NOT EXISTS Review (
    review_id INT PRIMARY KEY AUTO_INCREMENT,
    rental_id INT,
    customer_id INT,
    vehicle_id INT,
    rating INT CHECK (rating >= 1 AND rating <= 5),
    comments TEXT,
    review_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (rental_id) REFERENCES Rental(rental_id),
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id),
    FOREIGN KEY (vehicle_id) REFERENCES Vehicle(vehicle_id)
);

-- 10. Admin Table
CREATE TABLE IF NOT EXISTS Admin (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role VARCHAR(50) DEFAULT 'SUPER_ADMIN'
);

-- 11. Maintenance Log Table
CREATE TABLE IF NOT EXISTS MaintenanceLog (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id INT,
    maintenance_date DATE NOT NULL,
    description TEXT NOT NULL,
    cost DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (vehicle_id) REFERENCES Vehicle(vehicle_id)
);

-- Sample Data Ingestion

-- Loyalty Tiers (4 tiers)
INSERT INTO LoyaltyTier (tier_name, discount_rate, required_points) VALUES
('Bronze', 0.00, 0),
('Silver', 5.00, 1000),
('Gold', 10.00, 5000),
('Platinum', 15.00, 10000);

-- Vehicle Types
INSERT INTO VehicleType (type_name, daily_rate) VALUES
('Economy', 40.00),
('Compact', 50.00),
('Mid-Size', 65.00),
('Full-Size', 80.00),
('SUV', 100.00),
('Luxury', 150.00);

-- Locations
INSERT INTO Location (name, address, city, state, zip_code) VALUES
('Downtown Main', '123 Main St', 'Metropolis', 'NY', '10001'),
('Airport Branch', '456 Airport Rd', 'Metropolis', 'NY', '10002'),
('Westside Plaza', '789 West Ave', 'Gotham', 'NJ', '07001');

-- Coupons
INSERT INTO Coupon (code, discount_percentage, valid_until) VALUES
('SUMMER23', 10.00, '2025-12-31'),
('WELCOME', 5.00, '2025-12-31');

-- Admins
INSERT INTO Admin (username, password_hash, email) VALUES
('admin', 'admin123', 'admin@carrental.com');

-- Vehicles
INSERT INTO Vehicle (make, model, year, license_plate, status, type_id, location_id, mileage) VALUES
('Toyota', 'Corolla', 2022, 'ABC-1234', 'AVAILABLE', 1, 1, 15000),
('Honda', 'Civic', 2021, 'XYZ-9876', 'AVAILABLE', 2, 1, 22000),
('Ford', 'Explorer', 2023, 'LMN-4567', 'AVAILABLE', 5, 2, 5000),
('BMW', '3 Series', 2022, 'QWE-1111', 'AVAILABLE', 6, 3, 12000),
('Chevrolet', 'Malibu', 2020, 'RTY-2222', 'MAINTENANCE', 3, 1, 45000);

-- Customers
INSERT INTO Customer (first_name, last_name, email, password_hash, phone_number, driver_license_number, loyalty_points, tier_id) VALUES
('John', 'Doe', 'john.doe@example.com', 'pass123', '555-0101', 'DL-123456', 1500, 2),
('Jane', 'Smith', 'jane.smith@example.com', 'pass456', '555-0202', 'DL-654321', 500, 1);

-- Sample Rentals
INSERT INTO Rental (customer_id, vehicle_id, pickup_date, return_date, actual_return_date, total_cost, status) VALUES
(1, 1, '2023-01-01', '2023-01-05', '2023-01-05', 160.00, 'COMPLETED'),
(2, 2, '2023-02-10', '2023-02-15', NULL, 250.00, 'ACTIVE');

-- Sample Payment for completed rental
INSERT INTO Payment (rental_id, amount, payment_method, status) VALUES
(1, 160.00, 'CREDIT_CARD', 'SUCCESS');
