package com.lostandfound.main;

import com.lostandfound.gui.LoginFrame;
import com.lostandfound.dao.DatabaseConnection;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Test database connection
        if (DatabaseConnection.getConnection() != null) {
            System.out.println("Application started successfully!");
            
            // Set Look and Feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            // Start the application
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        } else {
            System.err.println("Failed to connect to database. Please check your configuration.");
            JOptionPane.showMessageDialog(null, 
                "Failed to connect to database!\nPlease check:\n" +
                "1. MySQL is running\n" +
                "2. Database 'lost_and_found_db' exists\n" +
                "3. Username and password are correct in DatabaseConnection.java",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}