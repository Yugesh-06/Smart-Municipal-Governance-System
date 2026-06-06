package com.smartgov.admin.model;

// Note: Ensure you have the Jackson library dependency in your project (Maven/Gradle) 
// for JSON serialization/deserialization.

public class BudgetAllocation {
    
    // Fields for both State and Local Allocations
    private Integer year;
    private Double allocationCrores;
    private String purpose;

    // Local Allocation specific fields
    private Integer municipalityId; 
    private String departmentName; 
    private String imagePath; // Optional path for frontend

    // --- NEW FIX: DEFAULT CONSTRUCTOR (REQUIRED) ---
    public BudgetAllocation() {
        // Required by Jackson/Spring to create an instance before setting properties
    }

    // --- Existing Constructors ---
    // For State Budget (municipalityId will be null or 0)
    public BudgetAllocation(Integer year, Double allocationCrores, String purpose) {
        this.year = year;
        this.allocationCrores = allocationCrores;
        this.purpose = purpose;
        this.municipalityId = 0; // Convention: 0 for State/Central
    }

    // For Local Allocation
    public BudgetAllocation(Integer year, Integer municipalityId, String departmentName, 
                            Double allocationCrores, String purpose, String imagePath) {
        this.year = year;
        this.municipalityId = municipalityId;
        this.departmentName = departmentName;
        this.allocationCrores = allocationCrores;
        this.purpose = purpose;
        this.imagePath = imagePath;
    }

    // --- Getters and Setters (Ensure ALL fields have them for Jackson to work) ---
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    
    public Double getAllocationCrores() { return allocationCrores; }
    public void setAllocationCrores(Double allocationCrores) { this.allocationCrores = allocationCrores; }
    
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    
    public Integer getMunicipalityId() { return municipalityId; }
    public void setMunicipalityId(Integer municipalityId) { this.municipalityId = municipalityId; }
    
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}