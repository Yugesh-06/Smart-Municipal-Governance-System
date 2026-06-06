package com.smartgov.admin.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.smartgov.admin.model.BudgetAllocation;
import com.smartgov.admin.service.AdminBudgetService;

public class BudgetPanel extends JPanel {
    
    private final int municipalityId;
    private final AdminBudgetService adminService;

    // Form fields for Local Allocation
    private JTextField localYearField;
    private JTextField localDeptField;
    private JTextField localAllocationField;
    private JTextField localPurposeField;
    private JTextField localImagePathField;

    // The constructor that MainDashboardFrame is looking for.
    public BudgetPanel(int municipalityId) {
        this.municipalityId = municipalityId;
        this.adminService = new AdminBudgetService(); 
        
        // Use a BoxLayout or GridBagLayout for flexible arrangement of the two main sections
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); 

        // 1. Add the State Budget Section (Placeholder for now)
        add(createStateBudgetPanel());
        
        // Add a separator
        add(new JSeparator(SwingConstants.HORIZONTAL));
        
        // 2. Add the Local Budget Submission Section
        add(createLocalBudgetPanel()); 
    }

    // --- Panel Creation Methods ---

    private JPanel createStateBudgetPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("State Budget Overview (Updates Public View)"));
        
        // Placeholder content (As State logic is slightly different, keep it simple for now)
        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Budget Year:"));
        form.add(new JTextField(10));
        form.add(new JLabel("Allocation (Crores):"));
        form.add(new JTextField(10));
        form.add(new JLabel("Highlights/Purpose:"));
        form.add(new JTextField(10));
        
        JPanel buttonPanel = new JPanel();
        JButton submitStateButton = new JButton("Submit State Budget");
        buttonPanel.add(submitStateButton);

        panel.add(form, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JPanel createLocalBudgetPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Local Allocation for Municipality ID: " + municipalityId));
        
        // Setup Form Fields
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        
        localYearField = new JTextField(String.valueOf(java.time.Year.now().getValue()));
        localDeptField = new JTextField();
        localAllocationField = new JTextField();
        localPurposeField = new JTextField();
        localImagePathField = new JTextField();

        form.add(new JLabel("Budget Year:"));
        form.add(localYearField);
        form.add(new JLabel("Department Name:"));
        form.add(localDeptField);
        form.add(new JLabel("Allocation (Crores):"));
        form.add(localAllocationField);
        form.add(new JLabel("Purpose Details:"));
        form.add(localPurposeField);
        form.add(new JLabel("Image Path (e.g. images/pw.jpg):"));
        form.add(localImagePathField);
        
        // Submission Button
        JPanel buttonPanel = new JPanel();
        JButton submitLocalButton = new JButton("Submit Local Departmental Allocation");
        submitLocalButton.addActionListener(e -> submitLocalBudget());
        buttonPanel.add(submitLocalButton);

        panel.add(form, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- Submission Logic ---

    private void submitLocalBudget() {
        try {
            BudgetAllocation allocation = new BudgetAllocation();
            
            // 1. Data Validation and Parsing
            allocation.setMunicipalityId(this.municipalityId);
            allocation.setYear(Integer.parseInt(localYearField.getText()));
            allocation.setDepartmentName(localDeptField.getText());
            allocation.setAllocationCrores(Double.parseDouble(localAllocationField.getText()));
            allocation.setPurpose(localPurposeField.getText());
            allocation.setImagePath(localImagePathField.getText());

            // Simple check that required fields aren't empty
            if (allocation.getDepartmentName().isBlank() || allocation.getPurpose().isBlank() || allocation.getAllocationCrores() <= 0) {
                 JOptionPane.showMessageDialog(this, "Please fill all required fields correctly.", "Input Error", JOptionPane.WARNING_MESSAGE);
                 return;
            }

            // 2. Call the Service
            boolean success = adminService.submitLocalAllocation(allocation);

            // 3. Handle Response
            if (success) {
                JOptionPane.showMessageDialog(this, "Local Allocation submitted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                // Clear fields after successful submission
                localAllocationField.setText("");
                localPurposeField.setText("");
                localImagePathField.setText("");
            } else {
                // This is the error message from your screenshot:
                JOptionPane.showMessageDialog(this, "Failed to submit Local Allocation. Check API connection and server logs.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Year and Allocation.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}