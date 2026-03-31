# 🚗 Car Rental System - OOPs Project

## Overivew
Welcome to the Car Rental System, a fully functional Command Line Interface (CLI) application built using modern Java 8+ features and MySQL. 

This project demonstrates strong Object-Oriented Programming (OOP) principles, Database Design, and Software Engineering methodologies, and fulfills the final project requirements for the BSCS degree.

### Team Members
* Member 1 - Database & Backend Lead
* Member 2 - Core Logic & Business Layer
* Member 3 - User Interface & Integration

## Key Features Implemented (10/10)
1. **Customer Management**: User registration, authentication, login sessions, and distinct user roles.
2. **Vehicle Search & Filter**: 4 Filter criteria (Make, Type, Location, Status) handled intelligently via the DB.
3. **Rental Booking System**: Dynamic pricing, booking constraints, date validation.
4. **Payment Processing**: Multi-method (Cash, CC, Debit) abstraction layer.
5. **Rental Return Management**: Dynamic late penalties and return condition handling.
6. **Review & Rating System**: 5-star scaling for specific returned vehicles with comment persistency.
7. **Loyalty Program**: 4-Tier programmatic discount system (Bronze, Silver, Gold, Platinum).
8. **Coupon / Discount System**: Time-bound specific promotional codes.
9. **Rental History**: Traceable booking logs filtered by session customer.
10. **Customer Profile Settings**: Point tracking and Tier display mechanism.

## Getting Started

### Prerequisites
* Java 8 or higher
* MySQL 8.0 Server
* JDBC Driver (MySQL Connector/J)

### Database Setup
1. Open your MySQL client (e.g., MySQL Workbench).
2. Execute the provided `sql/schema.sql` script to create the DB footprint, all 11 tables, and populate baseline sample data.
3. In `src/com/carrental/dao/DatabaseManager.java`, modify URL, USER, and PASSWORD if your local MySQL settings differ from default `root` and `password`.

### Compilation & Running
Open your terminal from the project root and ensure `mysql-connector-j-8.x.x.jar` is in your classpath.
```bash
# Compile all source files
javac -d bin src/com/carrental/**/*.java src/com/carrental/*.java

# Run the project
java -cp "bin;mysql-connector-java.jar" com.carrental.Main
```

### Navigating the App
If running default sample data, login with:
* Email: `john.doe@example.com`
* Password: `pass123`

Enjoy the app!
