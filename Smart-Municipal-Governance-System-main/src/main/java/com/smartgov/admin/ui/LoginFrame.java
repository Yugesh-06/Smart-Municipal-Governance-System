package com.smartgov.admin.ui;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;

import javax.swing.JButton;
import javax.swing.JFrame; // ADDED
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.smartgov.admin.dao.AdminDAO;
import com.smartgov.admin.model.Admin;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {
        super("SmartGov Admin Login");
        initializeComponents();
        setupLayout();
        attachListeners();
        
        // Window settings
        this.setSize(400, 250);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null); // Center the window
        this.setVisible(true);
    }

    private void initializeComponents() {
        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);
        loginButton = new JButton("Login");
    }

    private void setupLayout() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title
        JLabel title = new JLabel("Admin Portal", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        // Username Label
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Admin ID / Email:"), gbc);

        // Username Field
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(usernameField, gbc);

        // Password Label
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Password:"), gbc);

        // Password Field
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(passwordField, gbc);

        // Login Button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(loginButton, gbc);

        this.setContentPane(panel);
    }

    private void attachListeners() {
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
    }

    /**
     * Executes the login logic using the AdminDAO to check credentials against the database.
     * Replaces the old temporary hardcoded logic.
     */
    private void attemptLogin() {
        String adminId = usernameField.getText().trim(); // Use trim() to clean up whitespace
        String password = new String(passwordField.getPassword());
        
        // Instantiate AdminDAO
        AdminDAO adminDAO = new AdminDAO();
        
        // Call the DAO to authenticate the user against the database
        Optional<Admin> adminOptional = adminDAO.authenticateAdmin(adminId, password);

        if (adminOptional.isPresent()) {
            // Authentication successful
            Admin admin = adminOptional.get();

            this.dispose(); // Close login window
            
            // Navigate to the main application dashboard, passing the retrieved admin data
            // NOTE: You must have a MainDashboardFrame class available in your project.
            new MainDashboardFrame(admin.getFullName(), admin.getMunicipalityId());
            
        } else {
            // Authentication failed (DB query returned no row, or a silent SQLException occurred)
            JOptionPane.showMessageDialog(this, 
                "Invalid Admin ID or Password. Please try again.", 
                "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // NOTE: You likely need a public static void main(String[] args) 
    // method in a separate class (e.g., AdminApp) to launch this frame.
}