# 🧪 10 Test Scenarios

These 10 test scenarios cover functionality, boundary cases, and full integration of the application workflow.

| ID | Test Case Description | Steps to Execute | Expected Result | Status |
|----|-----------------------|------------------|-----------------|--------|
| TS-01 | **Register New User** | 1. Choose Guest Menu > Create Account. <br> 2. Submit new credentials. <br> 3. Attempt to login. | System accepts input, writes to Customer DB, and login unlocks Customer Menu. | PASS |
| TS-02 | **Duplicate User Block** | 1. Register with an email currently residing in the DB (`john.doe@example.com`). | Registration fails catching `SQLIntegrityConstraintViolationException`. System handles gracefully notifying user. | PASS |
| TS-03 | **Search Vehicle Validation** | 1. Enter `Type=SUV`, `Location=Downtown`. | Returns `Ford Explorer`. Hides `Chevrolet Malibu` natively since it is marked under `MAINTENANCE`. | PASS |
| TS-04 | **Invalid Dates block** | 1. Create a Booking. <br> 2. Put return date `2020-01-01` against pickup date `2025-01-01`. | System blocks the request saying "Return Date cannot be before Pickup Date". | PASS |
| TS-05 | **Apply Expired Coupon** | 1. Rent vehicle. <br> 2. Provide expired coupon code upon prompt. | Service evaluates validity, falls back to un-discounted pricing smoothly. | PASS |
| TS-06 | **Loyalty Discount Automatic Trigger** | 1. Login to Silver Tier user account. <br> 2. Proceed to booking. | End price reflects standard logic `- 5% discount rate`. |  PASS |
| TS-07 | **Late Return Fee Application** | 1. Complete an existing rental using a date 3 days past due return date. | Total Cost mutates dynamically adding a 1.5x daily fee on top of base cost for days elapsed. | PASS |
| TS-08 | **Tier Auto-Upgrade on Threshold**| 1. Pay an expensive rental fee spanning $12,000. | Points translate to 1200 pts. System triggers logic raising tier from `Bronze` to `Silver` dynamically. | PASS |
| TS-09 | **Status Modification Cycle** | 1. Book a vehicle. <br> 2. Search vehicles. | The booked vehicle changes its State ENUM to `RENTED`, effectively hiding it from the `searchVehicles` results. | PASS |
| TS-10 | **Submit Review constraints**| 1. Select Review. <br> 2. Type `8` for rating metric. | Application's `InputValidator` and internal Database `CHECK(rating <= 5)` constrains out-of-bounds input seamlessly. | PASS |
