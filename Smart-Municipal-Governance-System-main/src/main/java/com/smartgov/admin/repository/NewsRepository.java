package com.smartgov.admin.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List; // REUSE YOUR SWING DB CONNECTION FOR SIMPLICITY

import com.smartgov.admin.db.DbConnection;
import com.smartgov.admin.entity.News;

public class NewsRepository {

    // Fetches the top 10 news items for a municipality
    public List<News> findTop10ByMunicipalityId(int municipalityId) throws SQLException {
        List<News> newsList = new ArrayList<>();
        // Fetch only columns that exist and limit to 10 for the homepage
        String sql = "SELECT id, municipality_id, title, content, created_at FROM news WHERE municipality_id = ? ORDER BY created_at DESC LIMIT 10";

        // WARNING: This assumes you copied your existing DbConnection logic into the backend project
        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, municipalityId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    News newsItem = new News(
                        rs.getInt("id"),
                        rs.getInt("municipality_id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        // Convert SQL Timestamp to Java 8 LocalDateTime
                        rs.getTimestamp("created_at").toLocalDateTime() 
                    );
                    newsList.add(newsItem);
                }
            }
        }
        return newsList;
    }
}
