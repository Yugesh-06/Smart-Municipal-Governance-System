package com.smartgov.admin.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class ViewFeedbackPanel extends JPanel {

    private final int municipalityId;
    private JTable feedbackTable;
    private JTextArea detailsArea;
    private JLabel statusLabel;
    private JButton updateStatusButton;
    private DefaultTableModel tableModel;

    public ViewFeedbackPanel(int municipalityId) {
        this.municipalityId = municipalityId;
        setLayout(new BorderLayout(10, 10)); // Outer layout
        
        initializeTable();
       
        
        // Add components to the main panel
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(feedbackTable), createRightPanel());
        splitPane.setDividerLocation(500); // Adjust as needed
        
        this.add(createFilterPanel(), BorderLayout.NORTH);
        this.add(splitPane, BorderLayout.CENTER);
        
        // Load initial data (Dummy Data for now)
        loadFeedbackData();
    }
    
    // --- UI Initialization Methods ---
    
    private void initializeTable() {
        // Table Model setup
        String[] columnNames = {"ID", "Type", "Submitted By", "Date", "Status", "Location"};
        tableModel = new DefaultTableModel(null, columnNames) {
            // Make cells non-editable
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        feedbackTable = new JTable(tableModel);
        
        // Add listener to show details when a row is selected
        feedbackTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && feedbackTable.getSelectedRow() != -1) {
                displaySelectedFeedbackDetails();
            }
        });
    }
    
    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter & Search"));
        
        filterPanel.add(new JLabel("Status:"));
        String[] statuses = {"All", "New", "In Progress", "Resolved"};
        JComboBox<String> statusFilter = new JComboBox<>(statuses);
        
        filterPanel.add(statusFilter);
        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(new JTextField(20)); // Search bar
        
        // Placeholder for filter action (future DAO/Data Model integration)
        statusFilter.addActionListener(e -> {
            // TODO: Implement actual filtering logic here (calls to FeedbackDAO)
            System.out.println("Filtering by status: " + statusFilter.getSelectedItem());
        });

        return filterPanel;
    }
    
    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Complaint / Feedback Details"));
        
        detailsArea = new JTextArea(10, 40);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("Current Status: N/A");
        updateStatusButton = new JButton("Mark as In Progress");
        
        // Action to update status
        updateStatusButton.addActionListener(this::updateStatusAction);
        
        statusPanel.add(statusLabel);
        statusPanel.add(updateStatusButton);
        
        rightPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        rightPanel.add(statusPanel, BorderLayout.SOUTH);
        
        return rightPanel;
    }

    // --- Data & Action Methods ---
    
    /**
     * Placeholder method to load data. REPLACE with actual DAO/JDBC code.
     */
    private void loadFeedbackData() {
        // Clear existing data
        tableModel.setRowCount(0);

        // --- DUMMY DATA ---
        Vector<Object[]> data = new Vector<>();
        data.add(new Object[]{101, "Complaint", "John Doe", "2025-10-01", "New", "Sector 4, Main Rd"});
        data.add(new Object[]{102, "Feedback", "Jane Smith", "2025-09-28", "Resolved", "General Feedback"});
        data.add(new Object[]{103, "Complaint", "Priya Sharma", "2025-09-25", "In Progress", "Near Park Gate B"});
        // --- END DUMMY DATA ---
        
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }
    
    /**
     * Displays the full details for the currently selected row.
     * REPLACE the hardcoded description with a lookup from a full data model.
     */
    private void displaySelectedFeedbackDetails() {
        int selectedRow = feedbackTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        // Get values from the table model
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 4);
        
        // Dummy Full Description based on ID
        String fullDescription = "Complaint ID: " + id + "\n" +
                                 "Municipality ID: " + municipalityId + "\n\n";
        
        if (id == 101) {
            fullDescription += "Description: Large pothole near the main intersection causing tire damage. Needs immediate repair. Submitted a photo attachment.";
        } else if (id == 103) {
            fullDescription += "Description: Street light near the park has been flickering and is off after 10 PM for the last three days. Safety hazard.";
        } else {
            fullDescription += "Description: [Generic detail for other entries. You would fetch the actual long description from the database here.]";
        }

        detailsArea.setText(fullDescription);
        statusLabel.setText("Current Status: " + status);
        
        // Logic to toggle button text based on status
        if (status.equals("Resolved")) {
            updateStatusButton.setText("Completed");
            updateStatusButton.setEnabled(false);
        } else if (status.equals("In Progress")) {
            updateStatusButton.setText("Mark as Resolved");
            updateStatusButton.setEnabled(true);
        } else {
            updateStatusButton.setText("Mark as In Progress");
            updateStatusButton.setEnabled(true);
        }
    }
    
    /**
     * Handles the status update button click.
     * REPLACE with actual DAO/JDBC code to update the database.
     */
    private void updateStatusAction(ActionEvent e) {
        int selectedRow = feedbackTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a feedback/complaint item first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get the current ID and new status text
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String newStatus = updateStatusButton.getText().equals("Mark as Resolved") ? "Resolved" : "In Progress";
        
        // TODO: Call FeedbackDAO.updateStatus(id, newStatus) here.
        System.out.println("ACTION: Updating Feedback ID " + id + " to Status: " + newStatus);

        // For now, simulate the update in the UI
        tableModel.setValueAt(newStatus, selectedRow, 4);
        displaySelectedFeedbackDetails(); // Refresh the details panel
        
        JOptionPane.showMessageDialog(this, "Status updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
