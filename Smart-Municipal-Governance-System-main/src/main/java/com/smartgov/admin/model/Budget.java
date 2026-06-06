package com.smartgov.admin.model;

/**
 * Model class for both State Budget details and Local Allocation details.
 */
public class Budget {
    private int id;
    private int year;
    private String departmentName; // Used for local allocation
    private double allocationCrores;
    private String purpose; // Used for local allocation/state highlights
    private String imagePath; // Used for local allocation card view
    private int municipalityId; // Used for local allocation

    // --- Constructor for Local Budget Allocation ---
    public Budget(int id, int year, int municipalityId, String departmentName, double allocationCrores, String purpose, String imagePath) {
        this.id = id;
        this.year = year;
        this.municipalityId = municipalityId;
        this.departmentName = departmentName;
        this.allocationCrores = allocationCrores;
        this.purpose = purpose;
        this.imagePath = imagePath;
    }

    // --- Constructor for State Budget ---
    public Budget(int id, int year, double totalBudgetCrores, String highlights) {
        this.id = id;
        this.year = year;
        this.allocationCrores = totalBudgetCrores;
        this.purpose = highlights;
        this.municipalityId = 0; // State-level
    }
    
    // --- Getters and Setters (omitted for brevity, but needed for DAO/UI) ---
    // You must include all public getters and setters for all fields (id, year, departmentName, etc.)
}
