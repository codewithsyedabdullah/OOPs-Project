package com.carrental;

import com.carrental.model.*;
import com.carrental.service.CarRentalService;
import com.carrental.util.InputValidator;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static CarRentalService service = new CarRentalService();
    private static Customer loggedInCustomer = null;
    private static Admin loggedInAdmin = null;

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("      Welcome to the Car Rental System!           ");
        System.out.println("=================================================");
        
        try {
            boolean running = true;
            while (running) {
                if (loggedInCustomer == null && loggedInAdmin == null) {
                    showGuestMenu();
                } else if (loggedInAdmin != null) {
                    showAdminMenu();
                } else {
                    showCustomerMenu();
                }
            }
        } catch (Exception e) {
            System.err.println("\n--- SYSTEM CRASH DETECTED ---");
            e.printStackTrace();
        }
    }

    private static void showGuestMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Search Vehicles");
        System.out.println("4. Exit");
        
        int choice = InputValidator.getInt(scanner, "Enter choice: ");
        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                searchVehicles();
                break;
            case 4:
                System.out.println("Thank you for using our system. Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void showCustomerMenu() {
        System.out.println("\n--- Welcome " + loggedInCustomer.getFirstName() + " ---");
        System.out.println("1. Search & Book Vehicle");
        System.out.println("2. Return Vehicle");
        System.out.println("3. View Rental History");
        System.out.println("4. Submit Review");
        System.out.println("5. View Profile & Loyalty Status");
        System.out.println("6. Logout");
        
        int choice = InputValidator.getInt(scanner, "Enter choice: ");
        switch (choice) {
            case 1:
                searchAndBookVehicle();
                break;
            case 2:
                returnVehicle();
                break;
            case 3:
                viewRentalHistory();
                break;
            case 4:
                submitReview();
                break;
            case 5:
                viewProfile();
                break;
            case 6:
                loggedInCustomer = null;
                System.out.println("Logged out successfully.");
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void showAdminMenu() {
        System.out.println("\n--- Admin Dashboard ---");
        System.out.println("1. View All Rentals");
        System.out.println("2. View All Vehicles");
        System.out.println("3. Add New Vehicle");
        System.out.println("4. Delete Vehicle");
        System.out.println("5. View Revenue Report");
        System.out.println("6. Logout");
        
        int choice = InputValidator.getInt(scanner, "Enter Admin Choice: ");
        switch (choice) {
            case 1:
                adminViewAllRentals();
                break;
            case 2:
                adminViewAllVehicles();
                break;
            case 3:
                adminAddVehicle();
                break;
            case 4:
                adminDeleteVehicle();
                break;
            case 5:
                adminViewRevenue();
                break;
            case 6:
                loggedInAdmin = null;
                System.out.println("Admin Logged out.");
                break;
            default:
                System.out.println("Option not available.");
        }
    }

    private static void adminViewAllRentals() {
        System.out.println("\n--- All System Rentals ---");
        List<Rental> list = service.getAllRentals();
        if (list.isEmpty()) {
            System.out.println("No rentals found in the system.");
        } else {
            for (Rental r : list) {
                System.out.println("ID: " + r.getRentalId() + " | CustID: " + r.getCustomerId() + 
                                   " | VehID: " + r.getVehicleId() + " | Status: " + r.getStatus() + 
                                   " | Total: $" + r.getTotalCost());
            }
        }
    }

    private static void adminViewAllVehicles() {
        System.out.println("\n--- System Fleet ---");
        List<Vehicle> list = service.getAllVehicles();
        if (list.isEmpty()) {
            System.out.println("No vehicles in inventory.");
        } else {
            for (Vehicle v : list) {
                System.out.println("ID: " + v.getVehicleId() + " | " + v.toString());
            }
        }
    }

    private static void adminAddVehicle() {
        System.out.println("\n--- Add New Vehicle ---");
        Vehicle v = new Vehicle();
        v.setMake(InputValidator.getString(scanner, "Make: "));
        v.setModel(InputValidator.getString(scanner, "Model: "));
        v.setYear(InputValidator.getInt(scanner, "Year: "));
        v.setLicensePlate(InputValidator.getString(scanner, "License Plate: "));
        v.setStatus("AVAILABLE");
        
        // Show types
        List<VehicleType> types = service.getVehicleTypes();
        if (types.isEmpty()) {
            System.out.println("[ERROR] No Vehicle Types found in DB. Please run the INSERT statements in schema.sql!");
            return;
        }
        for (VehicleType vt : types) {
            System.out.println(vt.getTypeId() + ": " + vt.getTypeName());
        }
        v.setTypeId(InputValidator.getInt(scanner, "Select Type ID: "));

        // Show locations
        List<Location> locs = service.getLocations();
        if (locs.isEmpty()) {
            System.out.println("[ERROR] No Locations found in DB. Please run the INSERT statements in schema.sql!");
            return;
        }
        for (Location l : locs) {
            System.out.println(l.getLocationId() + ": " + l.getName());
        }
        v.setLocationId(InputValidator.getInt(scanner, "Select Location ID: "));
        v.setMileage(InputValidator.getInt(scanner, "Starting Mileage: "));

        if (service.addVehicle(v)) {
            System.out.println("Vehicle added to fleet successfully.");
        } else {
            System.out.println("Failed to add vehicle.");
        }
    }

    private static void adminDeleteVehicle() {
        int id = InputValidator.getInt(scanner, "Enter Vehicle ID to remove: ");
        if (service.deleteVehicle(id)) {
            System.out.println("Vehicle removed successfully.");
        } else {
            System.out.println("Failed to remove vehicle (It might have active rentals).");
        }
    }

    private static void adminViewRevenue() {
        double revenue = service.getTotalRevenueReport();
        System.out.println("\n--- Financial Report ---");
        System.out.println("Total System Revenue (Completed Rentals): $" + String.format("%.2f", revenue));
        System.out.println("----------------------------------------");
    }

    private static void login() {
        String email = InputValidator.getString(scanner, "Email: ");
        String password = InputValidator.getString(scanner, "Password: ");
        
        // 1. Check Customer Login
        loggedInCustomer = service.login(email, password);
        if (loggedInCustomer != null) {
            System.out.println("Login successful! Welcome " + loggedInCustomer.getFirstName());
            return;
        }

        // 2. Check Admin Login
        loggedInAdmin = service.loginAdmin(email, password);
        if (loggedInAdmin != null) {
            System.out.println("Admin Login successful! Welcome " + loggedInAdmin.getUsername());
            return;
        }

        System.out.println("Invalid email or password!");
    }

    private static void register() {
        System.out.println("\n--- Registration ---");
        Customer c = new Customer();
        c.setFirstName(InputValidator.getString(scanner, "First Name: "));
        c.setLastName(InputValidator.getString(scanner, "Last Name: "));
        c.setEmail(InputValidator.getString(scanner, "Email: "));
        c.setPasswordHash(InputValidator.getString(scanner, "Password: "));
        c.setPhoneNumber(InputValidator.getString(scanner, "Phone Number: "));
        c.setDriverLicenseNumber(InputValidator.getString(scanner, "Driver License: "));
        
        if (service.register(c)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed. Email or Driver License might already exist.");
        }
    }

    private static void searchVehicles() {
        System.out.println("\n--- Search Vehicles ---");
        String make = InputValidator.getString(scanner, "Make (leave blank to disregard): ");
        System.out.println("Vehicle Types:");
        List<VehicleType> types = service.getVehicleTypes();
        for (VehicleType vt : types) {
            System.out.println(vt.getTypeId() + " - " + vt.getTypeName() + " ($" + vt.getDailyRate() + "/day)");
        }
        String typeChoice = InputValidator.getString(scanner, "Type ID (leave blank to disregard): ");
        Integer typeId = typeChoice.isEmpty() ? null : Integer.parseInt(typeChoice);

        System.out.println("Locations:");
        List<Location> locations = service.getLocations();
        for (Location l : locations) {
            System.out.println(l.getLocationId() + " - " + l.getName() + " (" + l.getCity() + ")");
        }
        String locChoice = InputValidator.getString(scanner, "Location ID (leave blank to disregard): ");
        Integer locationId = locChoice.isEmpty() ? null : Integer.parseInt(locChoice);

        List<Vehicle> list = service.searchVehicles(make, typeId, locationId);
        if (list.isEmpty()) {
            System.out.println("No available vehicles found matching criteria.");
        } else {
            System.out.println("\nAvailable Vehicles:");
            for (Vehicle v : list) {
                System.out.println(v.getVehicleId() + ": " + v.toString());
            }
        }
    }

    private static void searchAndBookVehicle() {
        searchVehicles();
        System.out.println("\n--- Book a Vehicle ---");
        String choice = InputValidator.getString(scanner, "Enter Vehicle ID to book (or 0 to cancel): ");
        int vehicleId = Integer.parseInt(choice.isEmpty() ? "0" : choice);
        if (vehicleId == 0) return;

        LocalDate pickupDate = InputValidator.getDate(scanner, "Pickup Date");
        LocalDate returnDate = InputValidator.getDate(scanner, "Return Date");
        
        if (returnDate.isBefore(pickupDate)) {
            System.out.println("Return date cannot be before pickup date!");
            return;
        }

        String coupon = InputValidator.getString(scanner, "Coupon Code (leave blank if none): ");
        
        Rental rental = service.bookVehicle(loggedInCustomer.getCustomerId(), vehicleId, pickupDate, returnDate, coupon);
        if (rental != null) {
            System.out.println("\nBooking successful! Rental ID: " + rental.getRentalId());
            System.out.println("Total Estimated Cost: $" + rental.getTotalCost());
            
            // Payment
            String payChoice = InputValidator.getString(scanner, "Proceed to Payment? (Y/N): ");
            if (payChoice.equalsIgnoreCase("Y")) {
                String method = InputValidator.getString(scanner, "Payment Method (CREDIT_CARD / DEBIT_CARD / CASH): ");
                boolean paid = service.processPayment(rental.getRentalId(), rental.getTotalCost(), method.toUpperCase());
                if (paid) {
                    System.out.println("Payment processed successfully.");
                } else {
                    System.out.println("Payment failed.");
                }
            } else {
                System.out.println("Payment pending. Please pay at pickup/return.");
            }
        } else {
            System.out.println("Booking failed.");
        }
    }

    private static void returnVehicle() {
        System.out.println("\n--- Return a Vehicle ---");
        int rentalId = InputValidator.getInt(scanner, "Rental ID: ");
        LocalDate actualReturn = InputValidator.getDate(scanner, "Actual Return Date");
        
        if (service.returnVehicle(rentalId, actualReturn)) {
            System.out.println("Vehicle returned successfully!");
        } else {
            System.out.println("Return process failed. Invalid Rental ID or already completed.");
        }
    }

    private static void viewRentalHistory() {
        System.out.println("\n--- Your Rental History ---");
        List<Rental> list = service.getCustomerRentalHistory(loggedInCustomer.getCustomerId());
        if (list.isEmpty()) {
            System.out.println("No rental history found.");
        } else {
            for (Rental r : list) {
                System.out.println("Rental ID: " + r.getRentalId() + " | Vehicle ID: " + r.getVehicleId() + 
                                   " | Cost: $" + r.getTotalCost() + " | Status: " + r.getStatus());
            }
        }
    }

    private static void submitReview() {
        System.out.println("\n--- Submit a Review ---");
        int rentalId = InputValidator.getInt(scanner, "Rental ID that you are reviewing: ");
        int rating = InputValidator.getInt(scanner, "Rating (1-5): ");
        if (rating < 1 || rating > 5) {
            System.out.println("Rating must be between 1 and 5.");
            return;
        }
        String comments = InputValidator.getString(scanner, "Comments: ");
        
        // Fetch vehicle ID purely based on rental ID. Assuming valid input for CLI simplicity.
        // In a perfect system, we'd query rental details first. Let's do a hardcoded lookup hack or assume service validates.
        // Simplification: the underlying DAO needs vehicle_id. So let's ask for it or let DB handle constraints.
        int vehicleId = InputValidator.getInt(scanner, "Vehicle ID you rented: ");
        
        if (service.submitReview(rentalId, loggedInCustomer.getCustomerId(), vehicleId, rating, comments)) {
            System.out.println("Thank you for your review!");
        } else {
            System.out.println("Review submission failed.");
        }
    }

    private static void viewProfile() {
        System.out.println("\n--- Your Profile ---");
        Customer c = service.getCustomerProfile(loggedInCustomer.getCustomerId());
        if (c != null) {
            System.out.println("Name: " + c.getFirstName() + " " + c.getLastName());
            System.out.println("Email: " + c.getEmail());
            System.out.println("Loyalty Points: " + c.getLoyaltyPoints());
            LoyaltyTier t = service.getLoyaltyTier(c.getTierId());
            if (t != null) {
                System.out.println("Loyalty Tier: " + t.getTierName() + " (" + t.getDiscountRate() + "% discount on rentals)");
            }
        }
    }
}
