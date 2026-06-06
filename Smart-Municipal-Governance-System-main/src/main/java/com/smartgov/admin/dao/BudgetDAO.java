package com.smartgov.admin.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.smartgov.admin.db.DbConnection;
import com.smartgov.admin.model.Budget;

public class BudgetDAO {

    /**
     * Retrieves the latest Tamil Nadu state budget details.
     */
    public List<Budget> getLatestStateBudget() {
        // Query to get the latest (highest year) state budget
        String sql = "SELECT id, year, total_budget_crores, highlights FROM state_budget ORDER BY year DESC LIMIT 1";
        List<Budget> budgets = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                budgets.add(new Budget(
                    rs.getInt("id"),
                    rs.getInt("year"),
                    rs.getDouble("total_budget_crores"),
                    rs.getString("highlights")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return budgets;
    }

    /**
     * Retrieves all departmental budget allocations for a specific municipality and year.
     */
    public List<Budget> getLocalAllocations(int municipalityId, int year) {
        String sql = "SELECT id, municipality_id, budget_year, department_name, allocation_crores, purpose, image_path " +
                     "FROM local_budget_allocation WHERE municipality_id = ? AND budget_year = ? ORDER BY department_name";
        List<Budget> allocations = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, municipalityId);
            stmt.setInt(2, year);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    allocations.add(new Budget(
                        rs.getInt("id"),
                        rs.getInt("budget_year"),
                        rs.getInt("municipality_id"),
                        rs.getString("department_name"),
                        rs.getDouble("allocation_crores"),
                        rs.getString("purpose"),
                        rs.getString("image_path")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return allocations;
    }
    
    // NOTE: You will need separate methods for create/update/delete 
    // for both state_budget and local_budget_allocation for the Admin Portal.
}
