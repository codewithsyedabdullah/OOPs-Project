# 📚 System Design Document & UML Specification

## 1. System Architecture
The application uses a **3-Tier Architecture** to separate concerns:
1. **Presentation Layer (UI):** `com.carrental.Main` handles CLI views and user interactions.
2. **Business Logic Layer (Service):** `com.carrental.service.CarRentalService` orchestrates DAO operations and enforces business rules (coupon applicability, point rewards, late fee penalties).
3. **Data Access Layer (DAO):** `com.carrental.dao.*` interacts strictly with MySQL using JDBC, adhering to CRUD capabilities.

### Object-Oriented Design Principles Used
* **Encapsulation:** All fields inside `com.carrental.model` classes are private, accessed through strictly typed getters/setters.
* **Abstraction:** The UI (`Main.java`) never writes to the DB directly; it relies exclusively on `CarRentalService`.
* **Single Responsibility Principle (SRP):** Each DAO handles only one corresponding table domain (e.g. `VehicleDAO` only queries `Vehicle`).
* **Singleton Pattern:** Employed by `DatabaseManager` to limit excessive remote JDBC connections, pooling resources efficiently to exactly 1 ongoing connection per execution lifecycle.

---

## 2. UML Class Structure
```text
+-------------------------+     1..1     +--------------------------+
|       Main (UI)         |------------->|    CarRentalService      |
+-------------------------+              +--------------------------+
                                                      |
                                      +---------------+---------------+
                                      |               |               |
                                      v               v               v
                             +---------------+ +-------------+ +---------------+
                             | CustomerDAO   | |  VehicleDAO | |  RentalDAO    |
                             +---------------+ +-------------+ +---------------+
                                      |               |               |
                                      v               v               v
                             +---------------+ +-------------+ +---------------+
                             |  Customer     | |  Vehicle    | |  Rental       |
                             +---------------+ +-------------+ +---------------+
```

## 3. Database Entity-Relationship Overview
Built atop 11 dedicated normalized tables ensuring zero data redundancy (Third Normal Form - 3NF):
1. **LoyaltyTier:** `tier_id` (PK)
2. **Customer:** `customer_id` (PK), `tier_id` (FK)
3. **Location:** `location_id` (PK)
4. **VehicleType:** `type_id` (PK)
5. **Vehicle:** `vehicle_id` (PK), `type_id` (FK), `location_id` (FK)
6. **Coupon:** `coupon_id` (PK)
7. **Rental:** `rental_id` (PK), `customer_id` (FK), `vehicle_id` (FK), `coupon_id` (FK)
8. **Payment:** `payment_id` (PK), `rental_id` (FK)
9. **Review:** `review_id` (PK), `rental_id` (FK), `customer_id` (FK), `vehicle_id` (FK)
10. **MaintenanceLog:** `log_id` (PK), `vehicle_id` (FK)
11. **Admin:** `admin_id` (PK)
