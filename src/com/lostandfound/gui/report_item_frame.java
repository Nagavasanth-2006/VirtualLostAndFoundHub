package com.lostandfound.gui;

import com.lostandfound.dao.ItemDAO;
import com.lostandfound.dao.LocationDAO;
import com.lostandfound.model.Item;
import com.lostandfound.model.Location;
import com.lostandfound.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class ReportItemFrame {
    private User currentUser;
    private String status;
    private JPanel containerPanel;
    private ItemDAO itemDAO;
    private LocationDAO locationDAO;
    
    private JTextField itemNameField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryCombo;
    private JComboBox<Location> locationCombo;
    private JTextField dateField;
    
    public ReportItemFrame(User user, String status, JPanel containerPanel) {
        this.currentUser = user;
        this.status = status;
        this.containerPanel = containerPanel;
        this.itemDAO = new ItemDAO();
        this.locationDAO = new LocationDAO();
    }
    
    public void display() {
        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.setBackground(Color.WHITE);
        reportPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Report " + status + " Item");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(70, 130, 180));
        reportPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Item Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel nameLabel = new JLabel("Item Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(nameLabel, gbc);
        
        gbc.gridx = 1;
        itemNameField = new JTextField(25);
        itemNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(itemNameField, gbc);
        
        // Category
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(categoryLabel, gbc);
        
        gbc.gridx = 1;
        String[] categories = {"Electronics", "Documents", "Clothing", "Accessories", "Books", "Keys", "Wallet", "Phone", "Other"};
        categoryCombo = new JComboBox<>(categories);
        categoryCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(categoryCombo, gbc);
        
        // Location
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel locationLabel = new JLabel("Location:");
        locationLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(locationLabel, gbc);
        
        gbc.gridx = 1;
        locationCombo = new JComboBox<>();
        locationCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        List<Location> locations = locationDAO.getAllLocations();
        for (Location loc : locations) {
            locationCombo.addItem(loc);
        }
        formPanel.add(locationCombo, gbc);
        
        // Date
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel dateLabel = new JLabel("Date (YYYY-MM-DD):");
        dateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(dateLabel, gbc);
        
        gbc.gridx = 1;
        dateField = new JTextField(25);
        dateField.setFont(new Font("Arial", Font.PLAIN, 14));
        dateField.setText(new Date(System.currentTimeMillis()).toString());
        formPanel.add(dateField, gbc);
        
        // Description
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(descLabel, gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        descriptionArea = new JTextArea(5, 25);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        formPanel.add(descScroll, gbc);
        
        // Button Panel
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weighty = 0;
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        
        JButton submitButton = new JButton("Submit Report");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setBackground(new Color(60, 179, 113));
        submitButton.setForeground(Color.WHITE);
        submitButton.setPreferredSize(new Dimension(150, 35));
        submitButton.setFocusPainted(false);
        submitButton.addActionListener(e -> submitReport());
        
        JButton clearButton = new JButton("Clear");
        clearButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearButton.setBackground(new Color(169, 169, 169));
        clearButton.setForeground(Color.WHITE);
        clearButton.setPreferredSize(new Dimension(100, 35));
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> clearFields());
        
        buttonPanel.add(submitButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(clearButton);
        
        formPanel.add(buttonPanel, gbc);
        
        reportPanel.add(formPanel, BorderLayout.CENTER);
        containerPanel.add(reportPanel);
    }
    
    private void submitReport() {
        String itemName = itemNameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();
        Location location = (Location) locationCombo.getSelectedItem();
        String dateStr = dateField.getText().trim();
        
        if (itemName.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(containerPanel, 
                "Please fill all required fields!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            Date date = Date.valueOf(dateStr);
            
            Item item = new Item();
            item.setUserId(currentUser.getUserId());
            item.setItemName(itemName);
            item.setDescription(description);
            item.setCategory(category);
            item.setStatus(status);
            item.setDateReported(date);
            item.setLocationId(location.getLocationId());
            
            if (itemDAO.addItem(item)) {
                JOptionPane.showMessageDialog(containerPanel, 
                    "Item reported successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                clearFields();
            } else {
                JOptionPane.showMessageDialog(containerPanel, 
                    "Failed to report item. Please try again.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(containerPanel, 
                "Invalid date format! Use YYYY-MM-DD", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearFields() {
        itemNameField.setText("");
        descriptionArea.setText("");
        categoryCombo.setSelectedIndex(0);
        locationCombo.setSelectedIndex(0);
        dateField.setText(new Date(System.currentTimeMillis()).toString());
    }
}