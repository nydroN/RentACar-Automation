# 🚗 Rent A Car Management System

This project is a comprehensive, modern, and user-friendly desktop automation system developed for car rental companies. It allows for the management of core business processes such as customer management, vehicle fleet tracking, rental operations, and fine/damage records from a single central point.

## ✨ Key Features

* **Customer Management:** Adding new customers, tracking driver's license classes, and "Blacklist" status.
* **Vehicle Fleet Management:** Recording vehicle details such as license plate, brand, model, transmission, fuel type, daily price, and current status (Available, Rented, Maintenance).
* **Smart Rental Operations:**
    * **Automatic calculation** of the total rental fee between pickup and return dates.
    * Vehicle availability check (prevents a rented vehicle from being rented again on the same dates).
* **Fine and Damage Tracking:** Creating records for traffic fines or vehicle damages that occur during the rental period, and tracking their "Paid / Pending" status.
* **Real-Time Search:** Instant search and filtering feature across all tables without overloading the database.
* **Modern Interface:** A custom Java Swing interface designed with an eye-friendly "Dark Mode" color palette.

## 🛠️ Technologies & Architecture Used

* **Programming Language:** Java (JDK)
* **User Interface (GUI):** Java Swing
* **Database:** MySQL
* **Connectivity:** JDBC (Java Database Connectivity)
* **Architecture:** OOP (Object-Oriented Programming) and **DAO (Data Access Object)** Design Pattern

## ⚙️ Setup and Installation

### 1. Clone the Repository
```bash
git clone https://github.com/YOUR_USERNAME/RentACar-Automation.git
```

### 2. Database Setup
Start your local MySQL server (via XAMPP, WAMP, etc.) and run the following SQL script to create the database and necessary tables instantly:

```sql
CREATE DATABASE IF NOT EXISTS car_rent;
USE car_rent;

-- Customers Table
CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    national_id VARCHAR(11) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    driver_license_class VARCHAR(5) NOT NULL,
    blacklisted BOOLEAN DEFAULT FALSE
);

-- Vehicles Table
CREATE TABLE vehicles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    license_plate VARCHAR(20) UNIQUE NOT NULL,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    manufacture_year INT NOT NULL,
    transmission_type VARCHAR(20) NOT NULL,
    fuel_type VARCHAR(20) NOT NULL,
    daily_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL
);

-- Rentals Table
CREATE TABLE rentals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id INT NOT NULL,
    customer_id INT NOT NULL,
    pickup_date DATE NOT NULL,
    return_date DATE NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

-- Fines and Damages Table
CREATE TABLE fines_and_damages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id INT NOT NULL,
    customer_id INT NOT NULL,
    issue_date DATE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description TEXT NOT NULL,
    is_paid BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);
```

### 3. Database Connection
* Open the `src/main/java/utils/DBConnection.java` file.
* Update the `URL`, `USER`, and `PASSWORD` constants according to your local MySQL credentials.

### 4. Run the Application
* Ensure the `mysql-connector-j` library is included in your project dependencies.
* Run the `src/main/java/gui/MainDashboard.java` class to start the application.

## 👨‍💻 Developer

**Muhammed Ali Sümbül**  
Information Systems Engineering