package com.smartgov.admin.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException; // Use java.util.Date for table display
import java.util.Date;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.smartgov.admin.dao.NewsDAO;
import com.smartgov.admin.model.NewsEntry;

public class NewsPanel extends JPanel {

    private final int municipalityId;
    private JTable newsTable;
    private DefaultTableModel tableModel;
    private final NewsDAO newsDAO;
    private JButton addButton, editButton, deleteButton, refreshButton;

    public NewsPanel(int municipalityId) {
        this.municipalityId = municipalityId;
        this.newsDAO = new NewsDAO();
        
        setLayout(new BorderLayout(10, 10));
        
        setupTable();
        setupControlPanel();
        loadNewsEntries();
    }

    // ====================== METHOD DEFINITIONS ======================

    private void setupTable() {
        // --- COLUMN NAMES CORRECTED: Removed "Active" column ---
        String[] columnNames = {"ID", "Title", "Published Date", "Content"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // ID is Integer, Content is String, Published Date is Date/Timestamp
                return switch (columnIndex) {
                    case 0 -> Integer.class;
                    case 2 -> Date.class;
                    default -> super.getColumnClass(columnIndex);
                };
            }
        };
        newsTable = new JTable(tableModel);
        // Content column is now column index 3
        newsTable.getColumnModel().getColumn(3).setPreferredWidth(300); 
        JScrollPane scrollPane = new JScrollPane(newsTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void setupControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        refreshButton = new JButton("Refresh Data");
        addButton = new JButton("Add New News");
        editButton = new JButton("Edit Selected");
        deleteButton = new JButton("Delete Selected");
        
        controlPanel.add(refreshButton);
        controlPanel.add(new JSeparator(JSeparator.VERTICAL));
        controlPanel.add(addButton);
        controlPanel.add(editButton);
        controlPanel.add(deleteButton);
        
        add(controlPanel, BorderLayout.NORTH);

        // --- Attach Listeners ---
        refreshButton.addActionListener(e -> loadNewsEntries());
        addButton.addActionListener(e -> showNewsDialog(null));
        editButton.addActionListener(e -> handleEditAction());
        deleteButton.addActionListener(e -> handleDeleteAction());
    }

    private void loadNewsEntries() {
        tableModel.setRowCount(0); // Clear old data
        try {
            // NewsDAO is now guaranteed to work with the limited columns
            List<NewsEntry> entries = newsDAO.getAllNews(municipalityId);
            for (NewsEntry entry : entries) {
                tableModel.addRow(new Object[]{
                    entry.getId(),
                    entry.getTitle(),
                    entry.getPublishDate(), // This will display the 'created_at' timestamp
                    // Truncate content for table view
                    entry.getContent().length() > 50 ? entry.getContent().substring(0, 47) + "..." : entry.getContent()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Database error while loading News data. Check console for details.", 
                "DB Load Error", JOptionPane.ERROR_MESSAGE);
             e.printStackTrace();
        }
    }
    
    // --- CRUD Action Handlers ---

    private void handleEditAction() {
        int selectedRow = newsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a news item to edit.", "Select Item", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int entryId = (int) tableModel.getValueAt(selectedRow, 0);
            
            // --- CONSTRUCT ENTRY CORRECTED: Removed 'Active' parameter ---
            NewsEntry existingEntry = new NewsEntry(
                entryId,
                municipalityId,
                (String) tableModel.getValueAt(selectedRow, 1), // Title
                (String) tableModel.getValueAt(selectedRow, 3), // Content (now column index 3)
                null, // Publish Date 
                true  // Hardcoded to true since the DB column is missing
            );
            
            showNewsDialog(existingEntry);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error preparing selected row for edit: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void handleDeleteAction() {
        int selectedRow = newsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a news item to delete.", "Select Item", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int entryId = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete the news item ID: " + entryId + "?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                newsDAO.deleteNewsEntry(entryId);
                loadNewsEntries(); // Refresh table
                JOptionPane.showMessageDialog(this, "News item deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting news item: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showNewsDialog(NewsEntry entryToEdit) {
        JTextField titleField = new JTextField(30);
        JTextArea contentArea = new JTextArea(5, 30);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        
        // --- REMOVED: JCheckBox isActiveBox ---
        
        boolean isNew = (entryToEdit == null);
        String dialogTitle = isNew ? "Add New News Announcement" : "Edit News ID: " + entryToEdit.getId();

        if (!isNew) {
            titleField.setText(entryToEdit.getTitle());
            contentArea.setText(entryToEdit.getContent()); 
        }

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; panel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Content:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridheight = 3; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JScrollPane(contentArea), gbc);
        
        // --- REMOVED: isActiveBox from panel layout ---
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
            dialogTitle, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String title = titleField.getText().trim();
                String content = contentArea.getText().trim();
                // --- REMOVED: boolean isActive = isActiveBox.isSelected(); ---

                if (title.isEmpty() || content.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Title and Content cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (isNew) {
                    // --- CONSTRUCT ENTRY CORRECTED: isActive hardcoded to true ---
                    NewsEntry newEntry = new NewsEntry(municipalityId, title, content, true); 
                    newsDAO.createNewsEntry(newEntry);
                    JOptionPane.showMessageDialog(this, "News announcement added successfully (Status is defaulted by DB).", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    // Update existing entry
                    entryToEdit.setTitle(title);
                    entryToEdit.setContent(content);
                    // --- REMOVED: entryToEdit.setActive(isActive); ---
                    newsDAO.updateNewsEntry(entryToEdit);
                    JOptionPane.showMessageDialog(this, "News announcement updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
                
                loadNewsEntries(); // Refresh the table

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error during save: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }
}