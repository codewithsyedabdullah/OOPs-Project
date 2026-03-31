package com.carrental.dao;

import com.carrental.model.Coupon;
import com.carrental.model.LoyaltyTier;
import com.carrental.model.Payment;
import com.carrental.model.Review;
import com.carrental.model.VehicleType;
import com.carrental.model.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MiscDAO {

    public List<VehicleType> getAllVehicleTypes() {
        List<VehicleType> list = new ArrayList<>();
        String query = "SELECT * FROM VehicleType";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
             while (rs.next()) {
                 VehicleType vt = new VehicleType();
                 vt.setTypeId(rs.getInt("type_id"));
                 vt.setTypeName(rs.getString("type_name"));
                 vt.setDailyRate(rs.getDouble("daily_rate"));
                 list.add(vt);
             }
        } catch(Exception e) { e.printStackTrace(); }
        return list;
    }
    
    public List<Location> getAllLocations() {
        List<Location> list = new ArrayList<>();
        String query = "SELECT * FROM Location";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
             while (rs.next()) {
                 Location l = new Location();
                 l.setLocationId(rs.getInt("location_id"));
                 l.setName(rs.getString("name"));
                 l.setCity(rs.getString("city"));
                 l.setState(rs.getString("state"));
                 list.add(l);
             }
        } catch(Exception e) { e.printStackTrace(); }
        return list;
    }

    public LoyaltyTier getLoyaltyTierById(int tierId) {
        String query = "SELECT * FROM LoyaltyTier WHERE tier_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             stmt.setInt(1, tierId);
             ResultSet rs = stmt.executeQuery();
             if (rs.next()) {
                 LoyaltyTier lt = new LoyaltyTier();
                 lt.setTierId(rs.getInt("tier_id"));
                 lt.setTierName(rs.getString("tier_name"));
                 lt.setDiscountRate(rs.getDouble("discount_rate"));
                 lt.setRequiredPoints(rs.getInt("required_points"));
                 return lt;
             }
        } catch(Exception e) { e.printStackTrace(); }
        return null;
    }

    public Coupon getCouponByCode(String code) {
        String query = "SELECT * FROM Coupon WHERE code = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             stmt.setString(1, code);
             ResultSet rs = stmt.executeQuery();
             if (rs.next()) {
                 Coupon c = new Coupon();
                 c.setCouponId(rs.getInt("coupon_id"));
                 c.setCode(rs.getString("code"));
                 c.setDiscountPercentage(rs.getDouble("discount_percentage"));
                 c.setValidUntil(rs.getDate("valid_until"));
                 return c;
             }
        } catch(Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean createPayment(Payment payment) {
        String query = "INSERT INTO Payment (rental_id, amount, payment_method, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             stmt.setInt(1, payment.getRentalId());
             stmt.setDouble(2, payment.getAmount());
             stmt.setString(3, payment.getPaymentMethod());
             stmt.setString(4, payment.getStatus());
             return stmt.executeUpdate() > 0;
        } catch(Exception e) { e.printStackTrace(); }
        return false;
    }

    public boolean addReview(Review review) {
        String query = "INSERT INTO Review (rental_id, customer_id, vehicle_id, rating, comments) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             stmt.setInt(1, review.getRentalId());
             stmt.setInt(2, review.getCustomerId());
             stmt.setInt(3, review.getVehicleId());
             stmt.setInt(4, review.getRating());
             stmt.setString(5, review.getComments());
             return stmt.executeUpdate() > 0;
        } catch(Exception e) { e.printStackTrace(); }
        return false;
    }
    
    public double getVehicleDailyRate(int vehicleId) {
        String query = "SELECT vt.daily_rate FROM Vehicle v JOIN VehicleType vt ON v.type_id = vt.type_id WHERE v.vehicle_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             stmt.setInt(1, vehicleId);
             ResultSet rs = stmt.executeQuery();
             if (rs.next()) {
                 return rs.getDouble("daily_rate");
             }
        } catch(Exception e) { e.printStackTrace(); }
        return 0;
    }
}
