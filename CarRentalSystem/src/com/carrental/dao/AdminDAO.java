package com.carrental.dao;

import com.carrental.model.Admin;
import java.sql.*;

public class AdminDAO {
    public Admin authenticate(String email, String passwordHash) {
        String query = "SELECT * FROM Admin WHERE email = ? AND password_hash = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, email);
            stmt.setString(2, passwordHash);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Admin a = new Admin();
                a.setAdminId(rs.getInt("admin_id"));
                a.setUsername(rs.getString("username"));
                a.setPasswordHash(rs.getString("password_hash"));
                a.setEmail(rs.getString("email"));
                a.setRole(rs.getString("role"));
                return a;
            }
        } catch (SQLException e) {
            System.err.println("Admin Database Error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
