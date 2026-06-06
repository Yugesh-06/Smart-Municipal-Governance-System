package com.smartgov.admin.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {

    // --- ⚠️ UPDATE THESE CREDENTIALS ---
    private static final String URL = "jdbc:mysql://localhost:3306/smartgov_db"; 
    private static final String USER = "smartgov_app_user";     // <--- Your MySQL Username
    private static final String PASSWORD = "AppPassword123"; // <--- Your MySQL Password

    /**
     * Establishes a connection to the database.
     * @return A valid Connection object.
     * @throws SQLException if the connection fails (e.g., wrong credentials, DB down).
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Explicitly load the driver (Good practice, though often unnecessary in modern JDBC)
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Ensure the JAR is in the classpath.");
            // Wrap the ClassNotFoundException in an SQLException to simplify error handling upstream
            throw new SQLException("JDBC Driver not found.", e);
        }
    }
    
    /**
     * Utility method to safely close the connection.
     * Used typically in the finally blocks of DAO methods.
     * @param conn The connection object to close.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}