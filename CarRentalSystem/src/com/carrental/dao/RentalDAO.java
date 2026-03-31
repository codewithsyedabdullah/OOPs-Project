package com.carrental.dao;

import com.carrental.model.Rental;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {

    public int createRental(Rental rental) {
        String query = "INSERT INTO Rental (customer_id, vehicle_id, pickup_date, return_date, total_cost, status, coupon_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
             
            stmt.setInt(1, rental.getCustomerId());
            stmt.setInt(2, rental.getVehicleId());
            stmt.setDate(3, rental.getPickupDate());
            stmt.setDate(4, rental.getReturnDate());
            stmt.setDouble(5, rental.getTotalCost());
            stmt.setString(6, rental.getStatus());
            if (rental.getCouponId() != null) {
                stmt.setInt(7, rental.getCouponId());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }
            
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public Rental getRentalById(int rentalId) {
        String query = "SELECT * FROM Rental WHERE rental_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setInt(1, rentalId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Rental r = new Rental();
                r.setRentalId(rs.getInt("rental_id"));
                r.setCustomerId(rs.getInt("customer_id"));
                r.setVehicleId(rs.getInt("vehicle_id"));
                r.setPickupDate(rs.getDate("pickup_date"));
                r.setReturnDate(rs.getDate("return_date"));
                r.setActualReturnDate(rs.getDate("actual_return_date"));
                r.setTotalCost(rs.getDouble("total_cost"));
                r.setStatus(rs.getString("status"));
                r.setCouponId(rs.getInt("coupon_id") == 0 ? null : rs.getInt("coupon_id"));
                return r;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Rental> getRentalsByCustomerId(int customerId) {
        List<Rental> list = new ArrayList<>();
        String query = "SELECT * FROM Rental WHERE customer_id = ? ORDER BY pickup_date DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Rental r = new Rental();
                r.setRentalId(rs.getInt("rental_id"));
                r.setCustomerId(rs.getInt("customer_id"));
                r.setVehicleId(rs.getInt("vehicle_id"));
                r.setPickupDate(rs.getDate("pickup_date"));
                r.setReturnDate(rs.getDate("return_date"));
                r.setActualReturnDate(rs.getDate("actual_return_date"));
                r.setTotalCost(rs.getDouble("total_cost"));
                r.setStatus(rs.getString("status"));
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean completeRental(int rentalId, Date actualReturnDate, double finalCost) {
        String query = "UPDATE Rental SET actual_return_date = ?, total_cost = ?, status = 'COMPLETED' WHERE rental_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setDate(1, actualReturnDate);
            stmt.setDouble(2, finalCost);
            stmt.setInt(3, rentalId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public List<Rental> getAllRentals() {
        List<Rental> list = new ArrayList<>();
        String query = "SELECT * FROM Rental ORDER BY pickup_date DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Rental r = new Rental();
                r.setRentalId(rs.getInt("rental_id"));
                r.setCustomerId(rs.getInt("customer_id"));
                r.setVehicleId(rs.getInt("vehicle_id"));
                r.setPickupDate(rs.getDate("pickup_date"));
                r.setReturnDate(rs.getDate("return_date"));
                r.setActualReturnDate(rs.getDate("actual_return_date"));
                r.setTotalCost(rs.getDouble("total_cost"));
                r.setStatus(rs.getString("status"));
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
