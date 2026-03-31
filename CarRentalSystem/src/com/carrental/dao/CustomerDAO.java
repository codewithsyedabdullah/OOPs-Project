package com.carrental.dao;

import com.carrental.model.Customer;
import java.sql.*;

public class CustomerDAO {
    
    public Customer authenticate(String email, String passwordHash) {
        String query = "SELECT * FROM Customer WHERE email = ? AND password_hash = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, email);
            stmt.setString(2, passwordHash);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Customer c = new Customer();
                c.setCustomerId(rs.getInt("customer_id"));
                c.setFirstName(rs.getString("first_name"));
                c.setLastName(rs.getString("last_name"));
                c.setEmail(rs.getString("email"));
                c.setLoyaltyPoints(rs.getInt("loyalty_points"));
                c.setTierId(rs.getInt("tier_id"));
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Auth failed
    }

    public boolean registerCustomer(Customer customer) {
        String query = "INSERT INTO Customer (first_name, last_name, email, password_hash, phone_number, driver_license_number, tier_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, customer.getFirstName());
            stmt.setString(2, customer.getLastName());
            stmt.setString(3, customer.getEmail());
            stmt.setString(4, customer.getPasswordHash());
            stmt.setString(5, customer.getPhoneNumber());
            stmt.setString(6, customer.getDriverLicenseNumber());
            stmt.setInt(7, 1); // Default tier_id = 1 (Bronze)
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error during registration: " + e.getMessage());
        }
        return false;
    }

    public Customer getCustomerById(int customerId) {
        String query = "SELECT * FROM Customer WHERE customer_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Customer c = new Customer();
                c.setCustomerId(rs.getInt("customer_id"));
                c.setFirstName(rs.getString("first_name"));
                c.setLastName(rs.getString("last_name"));
                c.setEmail(rs.getString("email"));
                c.setPhoneNumber(rs.getString("phone_number"));
                c.setDriverLicenseNumber(rs.getString("driver_license_number"));
                c.setLoyaltyPoints(rs.getInt("loyalty_points"));
                c.setTierId(rs.getInt("tier_id"));
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean updateLoyaltyPoints(int customerId, int pointsToAdd) {
        String query = "UPDATE Customer SET loyalty_points = loyalty_points + ? WHERE customer_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setInt(1, pointsToAdd);
            stmt.setInt(2, customerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updateTier(int customerId, int tierId) {
        String query = "UPDATE Customer SET tier_id = ? WHERE customer_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setInt(1, tierId);
            stmt.setInt(2, customerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
