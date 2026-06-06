package com.smartgov.admin.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.smartgov.admin.db.DbConnection;
import com.smartgov.admin.model.NewsEntry;

public class NewsDAO {

    /**
     * Retrieves all news entries for a specific municipality.
     * CORRECTED to use existing DB columns: 'created_at' and ignores 'publish_date' and 'is_active'.
     */
    public List<NewsEntry> getAllNews(int municipalityId) throws SQLException {
        List<NewsEntry> newsList = new ArrayList<>();
        
        // --- CORRECTED SQL: Only select existing columns in your 'news' table ---
        // 'created_at' is used instead of the missing 'publish_date'.
        String sql = "SELECT id, title, content, created_at, municipality_id FROM news WHERE municipality_id = ? ORDER BY created_at DESC";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, municipalityId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    
                    // Since 'is_active' is missing in the DB, we must hardcode it to TRUE (or FALSE)
                    // for the Java object to be created.
                    boolean isActiveStatus = true; 

                    NewsEntry entry = new NewsEntry(
                        rs.getInt("id"),
                        rs.getInt("municipality_id"), // Use rs.getInt for municipality_id
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at"), // Mapped to NewsEntry's publishDate
                        isActiveStatus 
                    );
                    newsList.add(entry);
                }
            }
        }
        return newsList;
    }

    // ------------------- C (Create) -------------------

    /**
     * Creates a new news entry in the database.
     * CORRECTED: Removed 'is_active' from the insert query.
     */
    public void createNewsEntry(NewsEntry entry) throws SQLException {
        // SQL only includes columns that exist: municipality_id, title, content
        String sql = "INSERT INTO news (municipality_id, title, content) VALUES (?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, entry.getMunicipalityId());
            stmt.setString(2, entry.getTitle());
            stmt.setString(3, entry.getContent());
            // Removed: stmt.setBoolean(4, entry.isActive());

            stmt.executeUpdate();
        }
    }

    // ------------------- U (Update) -------------------

    /**
     * Updates an existing news entry.
     * CORRECTED: Removed 'is_active' from the update query.
     */
    public void updateNewsEntry(NewsEntry entry) throws SQLException {
        // SQL only updates existing columns: title, content
        String sql = "UPDATE news SET title = ?, content = ? WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, entry.getTitle());
            stmt.setString(2, entry.getContent());
            // Removed: stmt.setBoolean(3, entry.isActive());
            stmt.setInt(3, entry.getId()); // ID parameter moved to position 3

            stmt.executeUpdate();
        }
    }

    // ------------------- D (Delete) -------------------

    /**
     * Deletes a news entry by its ID. (No changes needed here)
     */
    public void deleteNewsEntry(int newsId) throws SQLException {
        String sql = "DELETE FROM news WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, newsId);
            stmt.executeUpdate();
        }
    }
}