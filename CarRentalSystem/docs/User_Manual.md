# 📖 User Manual

## Running the Application
Upon startup, the CLI will output a `Welcome` banner followed by the Guest Menu.

### **Guest Menu Options**
* **[1] Login**: Enter registered Email and Password. Upon success, you shift to the Member role.
* **[2] Register**: Follow the prompts to enter standard credentials (First/Last name, Phone, Driver's License). Wait for the "Success" tag before attempting login.
* **[3] Search Vehicles**: Enter Make (like "Toyota"), Type ID, and Location ID to view publicly available fleets. Leave any field blank to omit the filter.
* **[4] Exit**: Closes the thread.

### **Customer Interface Options**
* **[1] Search & Book Vehicle**: Operates exactly like Guest Search but prompts for Booking continuation. Once a vehicle is chosen, standard dates and Coupons will be evaluated to generate a live receipt and secure the status via Payment intent.
* **[2] Return Vehicle**: Used when a customer physically finishes the booking timeframe. Provide Rental ID and accurate Dropoff Date. Penalties evaluate automatically if late!
* **[3] View Rental History**: Shows a chronologically ordered digest of personal rentals inside the system database without seeing other customers' data.
* **[4] Submit Review**: Rate from 1 to 5 and provide written text on the experience.
* **[5] Profile & Tier**: Views current metadata alongside the precise Loyalty Tier achieved. 

**Pro Tip:** Every $10 spent nets 1 Loyalty Point! Rack them up to automatically evolve up to the Platinum Tier for massive rate discounts seamlessly applied on your next check-out!
