package com.carrental.dao;

import com.carrental.model.Vehicle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {
    
    public List<Vehicle> searchVehicles(String make, Integer typeId, Integer locationId, String status) {
        List<Vehicle> list = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM Vehicle WHERE 1=1 ");
        
        if (make != null && !make.isEmpty()) query.append("AND make LIKE ? ");
        if (typeId != null) query.append("AND type_id = ? ");
        if (locationId != null) query.append("AND location_id = ? ");
        if (status != null && !status.isEmpty()) query.append("AND status = ? ");
        
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {
             
            int paramIndex = 1;
            if (make != null && !make.isEmpty()) stmt.setString(paramIndex++, "%" + make + "%");
            if (typeId != null) stmt.setInt(paramIndex++, typeId);
            if (locationId != null) stmt.setInt(paramIndex++, locationId);
            if (status != null && !status.isEmpty()) stmt.setString(paramIndex++, status);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vehicle v = new Vehicle();
                v.setVehicleId(rs.getInt("vehicle_id"));
                v.setMake(rs.getString("make"));
                v.setModel(rs.getString("model"));
                v.setYear(rs.getInt("year"));
                v.setLicensePlate(rs.getString("license_plate"));
                v.setStatus(rs.getString("status"));
                v.setTypeId(rs.getInt("type_id"));
                v.setLocationId(rs.getInt("location_id"));
                v.setMileage(rs.getInt("mileage"));
                list.add(v);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public Vehicle getVehicleById(int vehicleId) {
        String query = "SELECT * FROM Vehicle WHERE vehicle_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setInt(1, vehicleId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Vehicle v = new Vehicle();
                v.setVehicleId(rs.getInt("vehicle_id"));
                v.setMake(rs.getString("make"));
                v.setModel(rs.getString("model"));
                v.setYear(rs.getInt("year"));
                v.setLicensePlate(rs.getString("license_plate"));
                v.setStatus(rs.getString("status"));
                v.setTypeId(rs.getInt("type_id"));
                v.setLocationId(rs.getInt("location_id"));
                v.setMileage(rs.getInt("mileage"));
                return v;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addVehicle(Vehicle v) {
        String query = "INSERT INTO Vehicle (make, model, year, license_plate, status, type_id, location_id, mileage) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, v.getMake());
            stmt.setString(2, v.getModel());
            stmt.setInt(3, v.getYear());
            stmt.setString(4, v.getLicensePlate());
            stmt.setString(5, v.getStatus());
            stmt.setInt(6, v.getTypeId());
            stmt.setInt(7, v.getLocationId());
            stmt.setInt(8, v.getMileage());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteVehicle(int vehicleId) {
        String query = "DELETE FROM Vehicle WHERE vehicle_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, vehicleId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Vehicle> getAllVehicles() {
        return searchVehicles(null, null, null, null);
    }

    public boolean updateVehicleStatus(int vehicleId, String status) {
        String query = "UPDATE Vehicle SET status = ? WHERE vehicle_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, status);
            stmt.setInt(2, vehicleId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
