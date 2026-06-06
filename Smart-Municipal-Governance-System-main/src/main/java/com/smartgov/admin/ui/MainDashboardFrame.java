package com.smartgov.admin.ui;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

// Ensure you have imported NewsPanel and BudgetPanel if they are in a different package
// import com.smartgov.admin.ui.NewsPanel; 
// import com.smartgov.admin.ui.BudgetPanel;

public class MainDashboardFrame extends JFrame {

    private final int municipalityId;

    public MainDashboardFrame(String adminName, int municipalityId) {
        super("SmartGov Admin Dashboard - " + adminName);
        this.municipalityId = municipalityId;

        initializeDashboard();

        // Window settings
        this.setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximize the window
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
    }

    private void initializeDashboard() {
        // Use a JTabbedPane to organize different admin functions
        JTabbedPane tabbedPane = new JTabbedPane();

        // 1. News Management Tab (FIXED)
        tabbedPane.addTab("News & Announcements", null, createNewsPanel(municipalityId), 
        "Manage News and Alerts");

        // 2. Financial Management Tab (FIXED)
        tabbedPane.addTab("Budget & Finance", null, createBudgetPanel(municipalityId), 
        "Manage Budget Details");

        // 3. Projects Tab (Already Correct)
        tabbedPane.addTab("Projects & Works", null, createProjectsPanel(municipalityId), 
        "Manage Public Works and Project Status");

        // 4. Feedback/Complaints Tab (Already Correct)
        tabbedPane.addTab("Feedback & Complaints", null, createComplaintsPanel(municipalityId), 
        "View and Respond to Citizen Feedback");

        this.add(tabbedPane, BorderLayout.CENTER);
    }

    // --- Panel Implementation Methods (FIXED) ---
    
    /**
     * FIX: Instantiates the actual NewsPanel.
     */
    private JPanel createNewsPanel(int mId) {
        // Assuming NewsPanel.java exists and takes municipalityId
        return new NewsPanel(mId); 
    }

    /**
     * FIX: Instantiates the actual BudgetPanel.
     */
    private JPanel createBudgetPanel(int mId) {
        // Assuming BudgetPanel.java exists and takes municipalityId
        return new BudgetPanel(mId);
    }

    // Projects is correct
    private JPanel createProjectsPanel(int mId) {
        // Instantiate the new functional panel
        return new ManageProjectsPanel(mId);
    }

    // Complaints is correct
    private JPanel createComplaintsPanel(int mId) {
        // Instantiate the new functional panel
        return new ViewFeedbackPanel(mId);
    }
}