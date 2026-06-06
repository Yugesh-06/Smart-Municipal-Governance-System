package com.smartgov.admin.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ManageProjectsPanel extends JPanel {

    private final int municipalityId;
    private JTable projectsTable;
    private JProgressBar progressBar;
    private JLabel financialSummary;
    private DefaultTableModel tableModel;

    public ManageProjectsPanel(int municipalityId) {
        this.municipalityId = municipalityId;
        setLayout(new BorderLayout(10, 10)); // Outer layout
        
        initializeTable();
        
        // Add components to the main panel
        this.add(createControlPanel(), BorderLayout.NORTH);
        this.add(new JScrollPane(projectsTable), BorderLayout.CENTER);
        this.add(createSummaryPanel(), BorderLayout.SOUTH);
        
        // Load initial data (Dummy Data for now)
        loadProjectData();
        updateSummary(); // Calculate initial summary
        
        // Add listener to update progress bar and summary on row selection
        projectsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && projectsTable.getSelectedRow() != -1) {
                updateProgressAndDetails();
            }
        });
    }

    // --- UI Initialization Methods ---
    
    private void initializeTable() {
        // Table Model setup
        String[] columnNames = {"ID", "Name", "Location", "Allotted (Lakhs)", "Spent (Lakhs)", "% Complete", "Status"};
        tableModel = new DefaultTableModel(null, columnNames) {
             @Override
             public boolean isCellEditable(int row, int column) {
                 return false;
             }
             @Override
             public Class<?> getColumnClass(int columnIndex) {
                 if (columnIndex == 3 || columnIndex == 4) return Double.class; // Financial columns
                 return super.getColumnClass(columnIndex);
             }
        };
        projectsTable = new JTable(tableModel);
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Project Actions"));
        
        JButton addButton = new JButton("Add New Project");
        JButton editButton = new JButton("Edit Selected Project");
        JButton deleteButton = new JButton("Delete Project");
        
        // Action listeners
        addButton.addActionListener(this::addNewProjectAction);
        editButton.addActionListener(this::editProjectAction);
        deleteButton.addActionListener(this::deleteProjectAction);
        
        controlPanel.add(addButton);
        controlPanel.add(editButton);
        controlPanel.add(deleteButton);

        return controlPanel;
    }
    
    private JPanel createSummaryPanel() {
        JPanel summaryPanel = new JPanel(new GridLayout(2, 1));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Project Summary"));
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("Select a project to view progress");
        
        financialSummary = new JLabel("Total Projects: 0 | Total Budget: 0.00 Lakhs");
        
        summaryPanel.add(progressBar);
        summaryPanel.add(financialSummary);
        
        return summaryPanel;
    }

    // --- Data & Action Methods ---

    /**
     * Placeholder method to load project data. REPLACE with actual DAO/JDBC code.
     */
    private void loadProjectData() {
        tableModel.setRowCount(0);

        // --- DUMMY DATA ---
        Vector<Object[]> data = new Vector<>();
        data.add(new Object[]{201, "Smart Drainage Phase 3", "Sector 4 & 5", 1250.50, 890.25, 71, "In Progress"});
        data.add(new Object[]{202, "Digital Traffic Signage", "CBD Area", 520.00, 480.00, 92, "Near Completion"});
        data.add(new Object[]{203, "Community Park Renovation", "Old Town Park", 310.75, 150.00, 48, "In Progress"});
        // --- END DUMMY DATA ---
        
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }
    
    /**
     * Updates the progress bar and summary for the selected project.
     */
    private void updateProgressAndDetails() {
        int selectedRow = projectsTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int percentComplete = (int) tableModel.getValueAt(selectedRow, 5);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        
        progressBar.setValue(percentComplete);
        progressBar.setString(name + " - " + percentComplete + "% Complete");
    }
    
    /**
     * Calculates and displays overall financial summary.
     */
    private void updateSummary() {
        int totalProjects = tableModel.getRowCount();
        double totalAllotted = 0;
        
        for (int i = 0; i < totalProjects; i++) {
            totalAllotted += (double) tableModel.getValueAt(i, 3);
        }
        
        financialSummary.setText(String.format("Total Projects: %d | Total Budget Allotted: %.2f Lakhs", totalProjects, totalAllotted));
    }

    // --- Button Actions ---
    
    /**
     * REPLACE with a call to open a detailed dialog for adding a new project.
     * This will involve ProjectDAO.insertProject().
     */
    private void addNewProjectAction(ActionEvent e) {
        JOptionPane.showMessageDialog(this, "Opening New Project Form for Municipality ID: " + municipalityId, "Action", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * REPLACE with a call to open an editor dialog pre-filled with selected project data.
     * This will involve ProjectDAO.updateProject().
     */
    private void editProjectAction(ActionEvent e) {
        int selectedRow = projectsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a project to edit.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        JOptionPane.showMessageDialog(this, "Editing Project ID: " + id, "Action", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * REPLACE with a call to delete the project from the database.
     * This will involve ProjectDAO.deleteProject().
     */
    private void deleteProjectAction(ActionEvent e) {
        int selectedRow = projectsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a project to delete.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete Project ID " + id + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // TODO: Call ProjectDAO.deleteProject(id) here.
            System.out.println("ACTION: Deleting Project ID: " + id);
            tableModel.removeRow(selectedRow); // Simulate delete in UI
            updateSummary(); // Recalculate summary
            JOptionPane.showMessageDialog(this, "Project deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
