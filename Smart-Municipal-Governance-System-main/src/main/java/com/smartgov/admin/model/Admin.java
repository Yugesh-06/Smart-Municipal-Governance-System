package com.smartgov.admin.model;

/**
 * Model class for an Admin user, holding details retrieved from the 'admin' table.
 */
public class Admin {
    private int id;
    private String username;
    private String fullName;
    private int municipalityId;
    private String role;

    // Constructor
    public Admin(int id, String username, String fullName, int municipalityId, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.municipalityId = municipalityId;
        this.role = role;
    }

    // --- Getters (Required by MainDashboardFrame and other classes) ---
    
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public int getMunicipalityId() {
        return municipalityId;
    }

    public String getRole() {
        return role;
    }

    // --- Setters (Optional, but included for completeness) ---

    public void setId(int id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setMunicipalityId(int municipalityId) {
        this.municipalityId = municipalityId;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
