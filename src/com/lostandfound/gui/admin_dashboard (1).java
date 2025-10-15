package com.lostandfound.gui;

import com.lostandfound.dao.ItemDAO;
import com.lostandfound.dao.UserDAO;
import com.lostandfound.model.Item;
import com.lostandfound.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private User currentAdmin;
    private JPanel contentPanel;
    private ItemDAO itemDAO;
    private UserDAO userDAO;
    
    public AdminDashboard(User admin) {
        this.currentAdmin = admin;
        this.itemDAO = new ItemDAO();
        this.userDAO = new UserDAO();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Admin Dashboard - " + currentAdmin.getUsername());
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(220, 20, 60));
        topPanel.setPreferredSize(new Dimension(1200, 60));
        
        JLabel welcomeLabel = new JLabel("  Admin Dashboard - " + currentAdmin.getUsername());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(139, 0, 0));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> logout());
        
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);
        
        // Menu Panel
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(5, 1, 5, 5));
        menuPanel.setPreferredSize(new Dimension(200, 750));
        menuPanel.setBackground(new Color(240, 248, 255));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton dashboardButton = createMenuButton("Dashboard");
        JButton manageItemsButton = createMenuButton("Manage Items");
        JButton manageUsersButton = createMenuButton("Manage Users");
        JButton reportsButton = createMenuButton("Reports");
        JButton settingsButton = createMenuButton("Settings");
        
        dashboardButton.addActionListener(e -> showDashboardPanel());
        manageItemsButton.addActionListener(e -> showManageItemsPanel());
        manageUsersButton.addActionListener(e -> showManageUsersPanel());
        reportsButton.addActionListener(e -> showReportsPanel());
        settingsButton.addActionListener(e -> showSettingsPanel());
        
        menuPanel.add(dashboardButton);
        menuPanel.add(manageItemsButton);
        menuPanel.add(manageUsersButton);
        menuPanel.add(reportsButton);
        menuPanel.add(settingsButton);
        
        // Content Panel
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        showDashboardPanel();
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(menuPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(220, 20, 60));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return button;
    }
    
    private void showDashboardPanel() {
        contentPanel.removeAll();
        
        JPanel dashPanel = new JPanel(new BorderLayout());
        dashPanel.setBackground(Color.WHITE);
        dashPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Dashboard Overview");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(220, 20, 60));
        dashPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Statistics Panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        int totalItems = itemDAO.getTotalItemsCount();
        int lostItems = itemDAO.getItemsCountByStatus("LOST");
        int foundItems = itemDAO.getItemsCountByStatus("FOUND");
        int claimedItems = itemDAO.getItemsCountByStatus("CLAIMED");
        int totalUsers = userDAO.getTotalUsersCount();
        
        statsPanel.add(createStatCard("Total Items", String.valueOf(totalItems), new Color(70, 130, 180)));
        statsPanel.add(createStatCard("Lost Items", String.valueOf(lostItems), new Color(220, 20, 60)));
        statsPanel.add(createStatCard("Found Items", String.valueOf(foundItems), new Color(60, 179, 113)));
        statsPanel.add(createStatCard("Claimed Items", String.valueOf(claimedItems), new Color(255, 140, 0)));
        statsPanel.add(createStatCard("Total Users", String.valueOf(totalUsers), new Color(138, 43, 226)));
        statsPanel.add(createStatCard("Pending Verification", "0", new Color(169, 169, 169)));
        
        dashPanel.add(statsPanel, BorderLayout.CENTER);
        
        contentPanel.add(dashPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 48));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(Box.createVerticalGlue());
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(valueLabel);
        card.add(Box.createVerticalGlue());
        
        return card;
    }
    
    private void showManageItemsPanel() {
        contentPanel.removeAll();
        
        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.setBackground(Color.WHITE);
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Manage Items");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        itemsPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Item", "Category", "Status", "Date", "Location", "Reported By", "Verified"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        List<Item> items = itemDAO.getAllItems();
        for (Item item : items) {
            model.addRow(new Object[]{
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                item.getStatus(),
                item.getDateReported(),
                item.getLocationName(),
                item.getUsername(),
                item.isVerified() ? "Yes" : "No"
            });
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(220, 20, 60));
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton verifyButton = new JButton("Verify Item");
        verifyButton.setFont(new Font("Arial", Font.BOLD, 14));
        verifyButton.setBackground(new Color(60, 179, 113));
        verifyButton.setForeground(Color.WHITE);
        verifyButton.setFocusPainted(false);
        verifyButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int itemId = (int) model.getValueAt(row, 0);
                if (itemDAO.verifyItem(itemId)) {
                    JOptionPane.showMessageDialog(this, "Item verified successfully!");
                    showManageItemsPanel();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item!");
            }
        });
        
        JButton deleteButton = new JButton("Delete Item");
        deleteButton.setFont(new Font("Arial", Font.BOLD, 14));
        deleteButton.setBackground(new Color(220, 20, 60));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete this item?", 
                    "Confirm Delete", 
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    int itemId = (int) model.getValueAt(row, 0);
                    if (itemDAO.deleteItem(itemId)) {
                        JOptionPane.showMessageDialog(this, "Item deleted successfully!");
                        showManageItemsPanel();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item!");
            }
        });
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> showManageItemsPanel());
        
        buttonPanel.add(verifyButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        itemsPanel.add(centerPanel, BorderLayout.CENTER);
        
        contentPanel.add(itemsPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showManageUsersPanel() {
        contentPanel.removeAll();
        
        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setBackground(Color.WHITE);
        usersPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Manage Users");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        usersPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Username", "Email", "Phone", "Role", "Created"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        List<User> users = userDAO.getAllUsers();
        for (User user : users) {
            model.addRow(new Object[]{
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getCreatedAt()
            });
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(220, 20, 60));
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton deleteButton = new JButton("Delete User");
        deleteButton.setFont(new Font("Arial", Font.BOLD, 14));
        deleteButton.setBackground(new Color(220, 20, 60));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String role = (String) model.getValueAt(row, 4);
                if ("ADMIN".equals(role)) {
                    JOptionPane.showMessageDialog(this, "Cannot delete admin users!");
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete this user?", 
                    "Confirm Delete", 
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    int userId = (int) model.getValueAt(row, 0);
                    if (userDAO.deleteUser(userId)) {
                        JOptionPane.showMessageDialog(this, "User deleted successfully!");
                        showManageUsersPanel();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user!");
            }
        });
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> showManageUsersPanel());
        
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        usersPanel.add(centerPanel, BorderLayout.CENTER);
        
        contentPanel.add(usersPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showReportsPanel() {
        contentPanel.removeAll();
        
        JPanel reportsPanel = new JPanel(new BorderLayout());
        reportsPanel.setBackground(Color.WHITE);
        reportsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("System Reports");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        reportsPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel reportContentPanel = new JPanel(new GridBagLayout());
        reportContentPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        
        int totalItems = itemDAO.getTotalItemsCount();
        int lostItems = itemDAO.getItemsCountByStatus("LOST");
        int foundItems = itemDAO.getItemsCountByStatus("FOUND");
        int claimedItems = itemDAO.getItemsCountByStatus("CLAIMED");
        int totalUsers = userDAO.getTotalUsersCount();
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        addReportField(reportContentPanel, gbc, "Total Items in System:", String.valueOf(totalItems));
        addReportField(reportContentPanel, gbc, "Lost Items:", String.valueOf(lostItems));
        addReportField(reportContentPanel, gbc, "Found Items:", String.valueOf(foundItems));
        addReportField(reportContentPanel, gbc, "Claimed Items:", String.valueOf(claimedItems));
        addReportField(reportContentPanel, gbc, "Total Users:", String.valueOf(totalUsers));
        addReportField(reportContentPanel, gbc, "Success Rate:", 
            String.format("%.1f%%", totalItems > 0 ? (claimedItems * 100.0 / totalItems) : 0));
        
        reportsPanel.add(reportContentPanel, BorderLayout.CENTER);
        
        contentPanel.add(reportsPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void addReportField(JPanel panel, GridBagConstraints gbc, String label, String value) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        panel.add(fieldLabel, gbc);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        valueLabel.setForeground(new Color(70, 130, 180));
        gbc.gridx = 1;
        panel.add(valueLabel, gbc);
        
        gbc.gridy++;
    }
    
    private void showSettingsPanel() {
        contentPanel.removeAll();
        
        JPanel settingsPanel = new JPanel(new BorderLayout());
        settingsPanel.setBackground(Color.WHITE);
        settingsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Admin Settings");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        settingsPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel settingsContent = new JPanel(new GridBagLayout());
        settingsContent.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel profileLabel = new JLabel("Admin Profile");
        profileLabel.setFont(new Font("Arial", Font.BOLD, 20));
        settingsContent.add(profileLabel, gbc);
        
        gbc.gridy++;
        addSettingField(settingsContent, gbc, "Username:", currentAdmin.getUsername());
        addSettingField(settingsContent, gbc, "Email:", currentAdmin.getEmail());
        addSettingField(settingsContent, gbc, "Role:", currentAdmin.getRole());
        
        settingsPanel.add(settingsContent, BorderLayout.CENTER);
        
        contentPanel.add(settingsPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void addSettingField(JPanel panel, GridBagConstraints gbc, String label, String value) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        panel.add(fieldLabel, gbc);
        
        JLabel valueLabel = new JLabel(value != null ? value : "N/A");
        valueLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 1;
        panel.add(valueLabel, gbc);
        
        gbc.gridy++;
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}