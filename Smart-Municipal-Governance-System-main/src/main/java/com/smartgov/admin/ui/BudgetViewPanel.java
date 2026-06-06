package com.smartgov.admin.ui;

import com.smartgov.admin.model.BudgetAllocation;
import com.smartgov.admin.service.AdminBudgetService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BudgetViewPanel extends JPanel {
    
    private final AdminBudgetService budgetService;
    private DefaultTableModel tableModel;

    public BudgetViewPanel() {
        // Assume service instance can be safely created here or passed via constructor
        this.budgetService = new AdminBudgetService(); 
        setLayout(new BorderLayout());
        
        String[] columnNames = {"Year", "Municipality ID", "Department", "Allocation (Cr)", "Purpose"};
        tableModel = new DefaultTableModel(columnNames, 0);
        JTable budgetTable = new JTable(tableModel);

        add(new JScrollPane(budgetTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Data");
        refreshButton.addActionListener(e -> loadBudgetTableData());
        
        JPanel controlPanel = new JPanel();
        controlPanel.add(refreshButton);
        add(controlPanel, BorderLayout.SOUTH);
        
        loadBudgetTableData();
    }

    private void loadBudgetTableData() {
        tableModel.setRowCount(0); // Clear existing rows
        
        try {
            List<BudgetAllocation> budgets = budgetService.fetchAllBudgets();
            
            if (budgets.isEmpty()) {
                // Show message only if data was fetched successfully but was empty (204)
                if (tableModel.getRowCount() == 0) { 
                    JOptionPane.showMessageDialog(this, "No budget data found on server.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }
            
            for (BudgetAllocation budget : budgets) {
                Object[] rowData = new Object[] {
                    budget.getYear(),
                    budget.getMunicipalityId() > 0 ? budget.getMunicipalityId() : "State",
                    budget.getDepartmentName() != null ? budget.getDepartmentName() : "N/A",
                    String.format("%,.2f", budget.getAllocationCrores()), 
                    budget.getPurpose()
                };
                tableModel.addRow(rowData);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching data. Is API server running?", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}