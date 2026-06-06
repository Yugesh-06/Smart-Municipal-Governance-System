package com.smartgov.admin.entity;

import java.time.LocalDateTime;

// NOTE: This class reflects the exact columns in your 'news' table
public class News {

    private int id;
    private int municipalityId;
    private String title;
    private String content;
    private LocalDateTime createdAt; // Matches TIMESTAMP type

    // Constructor (Used by Repository/Service)
    public News(int id, int municipalityId, String title, String content, LocalDateTime createdAt) {
        this.id = id;
        this.municipalityId = municipalityId;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public int getMunicipalityId() { return municipalityId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters are typically omitted in read-only API entities, but include if needed later
    public void setId(int id) { this.id = id; }
    // ... other setters if you need them
}