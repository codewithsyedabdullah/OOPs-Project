# 🛠️ Technical Report

## 1. Executive Summary
The Car Rental System encapsulates a powerful combination of **Relational Database Management Systems (RDBMS)** with heavy reliance on **Java 8 Standard Edition** paradigms. It acts as an abstraction model replicating real-world enterprise booking software logic.

## 2. Dependencies & Build Configuration
* **Java SDK**: Version 8 (Minimal reliance on functional interfaces `LocalDate`, mitigating legacy `Date` dependencies).
* **Driver Toolkit**: `mysql-connector-java-8.0.30+`.

## 3. Class Design Insight
`Main.java`: Functions inherently as a `while(true)` synchronous listener evaluating `Scanner(System.in)`. Utilizes heavy dependency to static helper methods built to cleanly loop the menu interfaces.

`CarRentalService`: Incorporates high-level validation such as dynamic Temporal logic to evaluate dates:
```java
long days = ChronoUnit.DAYS.between(pickupDate, returnDate);
```
Pricing calculations and Coupon arithmetic are centralized securely on the server-layer to prevent any theoretical client-side circumventions or unauthorized discount injection.

`InputValidator`: Overloads traditional string parsing bounds checks with continuous While-loops prompting valid answers on primitive mismatch bindings.

## 4. Implementation Details - Constraints 
All relationships are strongly mapped on an SQL basis.
* Setting `FOREIGN KEY` references ensures any orphaned reviews or payments trigger native integrity rejections. 
* Database Enum locking limits inputs of states (e.g. A Vehicle simply *cannot* hold a status string other than `AVAILABLE`, `RENTED`, or `MAINTENANCE`).

## 5. Security & Risk Analysis
Currently, Password Hashes are abstracted string inputs. In a production deployment, hooking `BCrypt` or `PBKDF2` to the DAO ingestion string is highly recommended to protect physical data leaks traversing the Data layer to persistent storage.

## 6. Project Timeline & Hindsight Overview
* **Weeks 1-2**: 11 unique tables instantiated.
* **Weeks 3-4**: Over 9 model objects & 4 Data Access Objects synchronized flawlessly.
* **Weeks 5-6**: Feature completion of Loyalty, Penalty algorithms alongside robust UI encapsulation. All metrics matched explicitly.
