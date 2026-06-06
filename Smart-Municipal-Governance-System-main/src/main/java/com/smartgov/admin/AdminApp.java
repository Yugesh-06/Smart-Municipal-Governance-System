package com.smartgov.admin;

import javax.swing.SwingUtilities;

import com.smartgov.admin.ui.LoginFrame;
public class AdminApp {

    public static void main(String[] args) {
        // Run the GUI creation on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Optional: Set a modern Look and Feel
                for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        javax.swing.UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                // Fallback to default look and feel
                e.printStackTrace();
            }
            
            // Launch the Login window
            new LoginFrame();
        });
    }
}
