package com.lostandfound.gui;

import com.lostandfound.dao.ItemDAO;
import com.lostandfound.dao.NotificationDAO;
import com.lostandfound.model.Item;
import com.lostandfound.model.Notification;
import com.lostandfound.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserDashboard extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private ItemDAO itemDAO;
    private NotificationDAO notificationDAO;
    
    public UserDashboard(User user) {
        this.currentUser = user;
        this.itemDAO = new ItemDAO();
        this.notificationDAO = new NotificationDAO();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("User Dashboard - " + currentUser.getUsername());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Top Panel with Welcome and Logout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(70, 130, 180));
        topPanel.setPreferredSize(new Dimension(1000, 60));
        
        JLabel welcomeLabel = new JLabel("  Welcome, " + currentUser.getUsername() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(220, 20, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> logout());
        
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);
        
        // Menu Panel
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(6, 1, 5, 5));
        menuPanel.setPreferredSize(new Dimension(200, 700));
        menuPanel.setBackground(new Color(240, 248, 255));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton reportLostButton = createMenuButton("Report Lost Item");
        JButton reportFoundButton = createMenuButton("Report Found Item");
        JButton searchButton = createMenuButton("Search Items");
        JButton myItemsButton = createMenuButton("My Items");
        JButton notificationsButton = createMenuButton("Notifications");
        JButton profileButton = createMenuButton("Profile");
        
        reportLostButton.addActionListener(e -> showReportItemPanel("LOST"));
        reportFoundButton.addActionListener(e -> showReportItemPanel("FOUND"));
        searchButton.addActionListener(e -> showSearchPanel());
        myItemsButton.addActionListener(e -> showMyItemsPanel());
        notificationsButton.addActionListener(e -> showNotificationsPanel());
        profileButton.addActionListener(e -> showProfilePanel());
        
        menuPanel.add(reportLostButton);
        menuPanel.add(reportFoundButton);
        menuPanel.add(searchButton);
        menuPanel.add(myItemsButton);
        menuPanel.add(notificationsButton);
        menuPanel.add(profileButton);
        
        // Content Panel
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        showDashboardHome();
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(menuPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return button;
    }
    
    private void showDashboardHome() {
        contentPanel.removeAll();
        
        JPanel homePanel = new JPanel(new GridBagLayout());
        homePanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        
        addProfileField(profilePanel, gbc, "Username:", currentUser.getUsername());
        addProfileField(profilePanel, gbc, "Email:", currentUser.getEmail());
        addProfileField(profilePanel, gbc, "Phone:", currentUser.getPhone());
        addProfileField(profilePanel, gbc, "Role:", currentUser.getRole());
        
        contentPanel.add(profilePanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void addProfileField(JPanel panel, GridBagConstraints gbc, String label, String value) {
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
}insets = new Insets(20, 20, 20, 20);
        
        JLabel titleLabel = new JLabel("Virtual Lost and Found Hub");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(70, 130, 180));
        gbc.gridx = 0;
        gbc.gridy = 0;
        homePanel.add(titleLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Helping you find what matters");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setForeground(Color.GRAY);
        gbc.gridy = 1;
        homePanel.add(subtitleLabel, gbc);
        
        contentPanel.add(homePanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showReportItemPanel(String status) {
        contentPanel.removeAll();
        new ReportItemFrame(currentUser, status, contentPanel).display();
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showSearchPanel() {
        contentPanel.removeAll();
        new SearchItemFrame(currentUser, contentPanel).display();
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showMyItemsPanel() {
        contentPanel.removeAll();
        
        JPanel myItemsPanel = new JPanel(new BorderLayout());
        myItemsPanel.setBackground(Color.WHITE);
        myItemsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("My Reported Items");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        myItemsPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Item Name", "Category", "Status", "Date", "Location"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        List<Item> items = itemDAO.getItemsByUserId(currentUser.getUserId());
        for (Item item : items) {
            model.addRow(new Object[]{
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                item.getStatus(),
                item.getDateReported(),
                item.getLocationName()
            });
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        
        myItemsPanel.add(scrollPane, BorderLayout.CENTER);
        
        contentPanel.add(myItemsPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showNotificationsPanel() {
        contentPanel.removeAll();
        
        JPanel notifPanel = new JPanel(new BorderLayout());
        notifPanel.setBackground(Color.WHITE);
        notifPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Notifications");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        notifPanel.add(titleLabel, BorderLayout.NORTH);
        
        List<Notification> notifications = notificationDAO.getNotificationsByUserId(currentUser.getUserId());
        
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);
        
        if (notifications.isEmpty()) {
            JLabel noNotifLabel = new JLabel("No notifications yet.");
            noNotifLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            listPanel.add(noNotifLabel);
        } else {
            for (Notification notif : notifications) {
                JPanel notifItem = new JPanel(new BorderLayout());
                notifItem.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));
                notifItem.setMaximumSize(new Dimension(700, 80));
                notifItem.setBackground(notif.isRead() ? Color.WHITE : new Color(255, 255, 200));
                
                JLabel messageLabel = new JLabel(notif.getMessage());
                messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                
                JLabel dateLabel = new JLabel(notif.getSentAt().toString());
                dateLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                dateLabel.setForeground(Color.GRAY);
                
                notifItem.add(messageLabel, BorderLayout.CENTER);
                notifItem.add(dateLabel, BorderLayout.SOUTH);
                
                listPanel.add(notifItem);
                listPanel.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(listPanel);
        notifPanel.add(scrollPane, BorderLayout.CENTER);
        
        contentPanel.add(notifPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showProfilePanel() {
        contentPanel.removeAll();
        
        JPanel profilePanel = new JPanel(new GridBagLayout());
        profilePanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel titleLabel = new JLabel("User Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        profilePanel.add(titleLabel, gbc);
        
        gbc.