package com.smartgov.admin.model;

import java.sql.Timestamp;

public class NewsEntry {
    private int id;
    private int municipalityId;
    private String title;
    private String content;
    private Timestamp publishDate;
    private boolean isActive;

    // Constructor for new entries
    public NewsEntry(int municipalityId, String title, String content, boolean isActive) {
        this.municipalityId = municipalityId;
        this.title = title;
        this.content = content;
        this.isActive = isActive;
    }

    // Constructor for retrieving from DB
    public NewsEntry(int id, int municipalityId, String title, String content, Timestamp publishDate, boolean isActive) {
        this(municipalityId, title, content, isActive);
        this.id = id;
        this.publishDate = publishDate;
    }

    // --- GETTERS ---
    public int getId() { return id; }
    public int getMunicipalityId() { return municipalityId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Timestamp getPublishDate() { return publishDate; }
    public boolean isActive() { return isActive; }
    
    // --- SETTERS (FIXES ERROR IN NewsPanel.java) ---
    
    public void setTitle(String title) { 
        this.title = title; 
    }
    
    /**
     * Setter for updating the news content.
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Setter for updating the active status (publish/unpublish).
     */
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }
}