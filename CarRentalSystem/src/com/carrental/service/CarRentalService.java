package com.carrental.service;

import com.carrental.dao.*;
import com.carrental.model.*;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class CarRentalService {
    private CustomerDAO customerDAO = new CustomerDAO();
    private VehicleDAO vehicleDAO = new VehicleDAO();
    private RentalDAO rentalDAO = new RentalDAO();
    private MiscDAO miscDAO = new MiscDAO();
    private AdminDAO adminDAO = new AdminDAO();

    // 1. Customer Management
    public Customer login(String email, String password) {
        return customerDAO.authenticate(email, password);
    }

    public Admin loginAdmin(String email, String password) {
        return adminDAO.authenticate(email, password);
    }

    public boolean register(Customer c) {
        return customerDAO.registerCustomer(c);
    }
    
    public Customer getCustomerProfile(int customerId) {
        return customerDAO.getCustomerById(customerId);
    }

    // 2. Vehicle Search
    public List<Vehicle> searchVehicles(String make, Integer typeId, Integer locationId) {
        // Return only available vehicles
        return vehicleDAO.searchVehicles(make, typeId, locationId, "AVAILABLE");
    }

    // 3. Rental Booking System & 8. Coupon System & 7. Loyalty Program Discount
    public Rental bookVehicle(int customerId, int vehicleId, LocalDate pickupDate, LocalDate returnDate, String couponCode) {
        // Validation check
        Vehicle v = vehicleDAO.getVehicleById(vehicleId);
        if (v == null || !"AVAILABLE".equals(v.getStatus())) {
            System.out.println("Vehicle unavailable for booking.");
            return null;
        }

        // Calculate days
        long days = ChronoUnit.DAYS.between(pickupDate, returnDate);
        if (days <= 0) days = 1;

        // Base Cost
        double dailyRate = miscDAO.getVehicleDailyRate(vehicleId);
        double totalCost = dailyRate * days;

        // Apply Loyalty Discount
        Customer c = customerDAO.getCustomerById(customerId);
        LoyaltyTier tier = miscDAO.getLoyaltyTierById(c.getTierId());
        if (tier != null && tier.getDiscountRate() > 0) {
            totalCost -= totalCost * (tier.getDiscountRate() / 100.0);
        }

        Integer couponId = null;
        // Apply Coupon Discount
        if (couponCode != null && !couponCode.isEmpty()) {
            Coupon coupon = miscDAO.getCouponByCode(couponCode);
            if (coupon != null && (coupon.getValidUntil() == null || !coupon.getValidUntil().before(Date.valueOf(LocalDate.now())))) {
                totalCost -= totalCost * (coupon.getDiscountPercentage() / 100.0);
                couponId = coupon.getCouponId();
            } else {
                System.out.println("Invalid or expired coupon code. Proceeding without coupon.");
            }
        }

        Rental rental = new Rental();
        rental.setCustomerId(customerId);
        rental.setVehicleId(vehicleId);
        rental.setPickupDate(Date.valueOf(pickupDate));
        rental.setReturnDate(Date.valueOf(returnDate));
        rental.setTotalCost(totalCost);
        rental.setStatus("ACTIVE");
        rental.setCouponId(couponId);

        int rentalId = rentalDAO.createRental(rental);
        if (rentalId > 0) {
            rental.setRentalId(rentalId);
            vehicleDAO.updateVehicleStatus(vehicleId, "RENTED");
            return rental;
        }
        return null;
    }

    // 4. Payment Processing
    public boolean processPayment(int rentalId, double amount, String paymentMethod) {
        Payment p = new Payment();
        p.setRentalId(rentalId);
        p.setAmount(amount);
        p.setPaymentMethod(paymentMethod);
        p.setStatus("SUCCESS");
        return miscDAO.createPayment(p);
    }

    // 5. Rental Return Management
    public boolean returnVehicle(int rentalId, LocalDate actualReturn) {
        Rental r = rentalDAO.getRentalById(rentalId);
        if (r == null || "COMPLETED".equals(r.getStatus())) return false;

        // Calculate if late
        LocalDate expectedReturn = r.getReturnDate().toLocalDate();
        double finalCost = r.getTotalCost();
        
        if (actualReturn.isAfter(expectedReturn)) {
            long lateDays = ChronoUnit.DAYS.between(expectedReturn, actualReturn);
            double dailyRate = miscDAO.getVehicleDailyRate(r.getVehicleId());
            // Penalty rate is 1.5x of daily rate for late days
            finalCost += (dailyRate * 1.5 * lateDays);
        }

        boolean updated = rentalDAO.completeRental(rentalId, Date.valueOf(actualReturn), finalCost);
        if (updated) {
            vehicleDAO.updateVehicleStatus(r.getVehicleId(), "AVAILABLE");
            
            // Add loyalty points (1 point per $10 spent)
            int pointsEarned = (int)(finalCost / 10);
            customerDAO.updateLoyaltyPoints(r.getCustomerId(), pointsEarned);
            
            checkAndUpgradeLoyaltyTier(r.getCustomerId());
        }
        return updated;
    }

    private void checkAndUpgradeLoyaltyTier(int customerId) {
        Customer c = customerDAO.getCustomerById(customerId);
        if (c != null) {
            int pts = c.getLoyaltyPoints();
            int newTier = 1; // Bronze
            if (pts >= 10000) newTier = 4; // Platinum
            else if (pts >= 5000) newTier = 3; // Gold
            else if (pts >= 1000) newTier = 2; // Silver
            
            if (newTier > c.getTierId()) {
                customerDAO.updateTier(customerId, newTier);
                System.out.println("Congratulations! You've been upgraded to Tier " + newTier + "!");
            }
        }
    }

    // 6. Review & Rating
    public boolean submitReview(int rentalId, int customerId, int vehicleId, int rating, String comments) {
        // Validation: Verify if rental exists and belongs to this customer
        Rental rental = rentalDAO.getRentalById(rentalId);
        if (rental == null) {
            System.out.println("[ERROR] Rental ID " + rentalId + " does not exist.");
            return false;
        }
        if (rental.getCustomerId() != customerId) {
            System.out.println("[ERROR] This rental does not belong to your account.");
            return false;
        }

        Review r = new Review();
        r.setRentalId(rentalId);
        r.setCustomerId(customerId);
        r.setVehicleId(vehicleId);
        r.setRating(rating);
        r.setComments(comments);
        return miscDAO.addReview(r);
    }

    // 9. Rental history
    public List<Rental> getCustomerRentalHistory(int customerId) {
        return rentalDAO.getRentalsByCustomerId(customerId);
    }
    
    // Admin Operations
    public List<Rental> getAllRentals() {
        return rentalDAO.getAllRentals();
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleDAO.getAllVehicles();
    }

    public boolean addVehicle(Vehicle v) {
        return vehicleDAO.addVehicle(v);
    }

    public boolean deleteVehicle(int vehicleId) {
        return vehicleDAO.deleteVehicle(vehicleId);
    }

    public double getTotalRevenueReport() {
        List<Rental> rentals = rentalDAO.getAllRentals();
        return rentals.stream()
                      .filter(r -> "COMPLETED".equals(r.getStatus()))
                      .mapToDouble(Rental::getTotalCost)
                      .sum();
    }

    // Utilities
    public List<Location> getLocations() {
        return miscDAO.getAllLocations();
    }
    
    public List<VehicleType> getVehicleTypes() {
        return miscDAO.getAllVehicleTypes();
    }
    
    public LoyaltyTier getLoyaltyTier(int tierId) {
        return miscDAO.getLoyaltyTierById(tierId);
    }
}
