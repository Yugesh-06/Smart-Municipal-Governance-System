package com.smartgov.admin.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import com.smartgov.admin.db.DbConnection;
import com.smartgov.admin.model.Admin;

public class AdminDAO {

    public Optional<Admin> authenticateAdmin(String username, String password) {
        
        // NOTE: This SQL assumes the 'admin' table exists and contains 'username' and 'password' columns.
        String sql = "SELECT id, full_name, municipality_id, role FROM admin WHERE username = ? AND password = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Successful authentication
                    Admin admin = new Admin(
                        rs.getInt("id"),
                        username, 
                        rs.getString("full_name"),
                        rs.getInt("municipality_id"),
                        rs.getString("role")
                    );
                    return Optional.of(admin);
                }
            }
        } catch (SQLException e) {
            // *** ENHANCED ERROR REPORTING (to show in console) ***
            System.err.println("--- FATAL DATABASE ERROR DURING AUTHENTICATION ---");
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
            // ------------------------------------
        }
        
        // Authentication failed (no matching row or SQLException)
        return Optional.empty();
    }
}