package com.lostandfound.gui;

import com.lostandfound.dao.ItemDAO;
import com.lostandfound.model.Item;
import com.lostandfound.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchItemFrame {
    private User currentUser;
    private JPanel containerPanel;
    private ItemDAO itemDAO;
    
    private JTextField searchField;
    private JComboBox<String> categoryCombo;
    private JComboBox<String> statusCombo;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    
    public SearchItemFrame(User user, JPanel containerPanel) {
        this.currentUser = user;
        this.containerPanel = containerPanel;
        this.itemDAO = new ItemDAO();
    }
    
    public void display() {
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Search Items");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(70, 130, 180));
        searchPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Search Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel searchLabel = new JLabel("Keyword:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        filterPanel.add(searchLabel);
        
        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        filterPanel.add(searchField);
        
        JLabel categoryLabel = new JLabel("  Category:");
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        filterPanel.add(categoryLabel);
        
        String[] categories = {"All", "Electronics", "Documents", "Clothing", "Accessories", "Books", "Keys", "Wallet", "Phone", "Other"};
        categoryCombo = new JComboBox<>(categories);
        categoryCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        filterPanel.add(categoryCombo);
        
        JLabel statusLabel = new JLabel("  Status:");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        filterPanel.add(statusLabel);
        
        String[] statuses = {"All", "LOST", "FOUND", "CLAIMED"};
        statusCombo = new JComboBox<>(statuses);
        statusCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        filterPanel.add(statusCombo);
        
        JButton searchButton = new JButton("Search");
        searchButton.setFont(new Font("Arial", Font.BOLD, 14));
        searchButton.setBackground(new Color(70, 130, 180));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(e -> performSearch());
        filterPanel.add(searchButton);
        
        JButton showAllButton = new JButton("Show All");
        showAllButton.setFont(new Font("Arial", Font.BOLD, 14));
        showAllButton.setBackground(new Color(60, 179, 113));
        showAllButton.setForeground(Color.WHITE);
        showAllButton.setFocusPainted(false);
        showAllButton.addActionListener(e -> showAllItems());
        filterPanel.add(showAllButton);
        
        // Results Table
        String[] columns = {"ID", "Item Name", "Category", "Status", "Date", "Location", "Reported By"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        resultsTable = new JTable(tableModel);
        resultsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        resultsTable.setRowHeight(25);
        resultsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        resultsTable.getTableHeader().setBackground(new Color(70, 130, 180));
        resultsTable.getTableHeader().setForeground(Color.WHITE);
        
        // Add double-click listener to view details
        resultsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = resultsTable.getSelectedRow();
                    if (row != -1) {
                        showItemDetails(row);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        searchPanel.add(centerPanel, BorderLayout.CENTER);
        
        containerPanel.add(searchPanel);
        
        // Load all items initially
        showAllItems();
    }
    
    private void performSearch() {
        String keyword = searchField.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();
        
        List<Item> items = itemDAO.searchItems(keyword, category, status);
        updateTable(items);
    }
    
    private void showAllItems() {
        searchField.setText("");
        categoryCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        
        List<Item> items = itemDAO.getAllItems();
        updateTable(items);
    }
    
    private void updateTable(List<Item> items) {
        tableModel.setRowCount(0);
        
        for (Item item : items) {
            tableModel.addRow(new Object[]{
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                item.getStatus(),
                item.getDateReported(),
                item.getLocationName(),
                item.getUsername()
            });
        }
    }
    
    private void showItemDetails(int row) {
        int itemId = (int) tableModel.getValueAt(row, 0);
        String itemName = (String) tableModel.getValueAt(row, 1);
        String category = (String) tableModel.getValueAt(row, 2);
        String status = (String) tableModel.getValueAt(row, 3);
        String date = tableModel.getValueAt(row, 4).toString();
        String location = (String) tableModel.getValueAt(row, 5);
        String reportedBy = (String) tableModel.getValueAt(row, 6);
        
        // Get full item details
        List<Item> allItems = itemDAO.getAllItems();
        Item selectedItem = null;
        for (Item item : allItems) {
            if (item.getItemId() == itemId) {
                selectedItem = item;
                break;
            }
        }
        
        if (selectedItem != null) {
            JDialog detailsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(containerPanel), "Item Details", true);
            detailsDialog.setSize(500, 400);
            detailsDialog.setLocationRelativeTo(containerPanel);
            
            JPanel detailsPanel = new JPanel(new GridBagLayout());
            detailsPanel.setBackground(Color.WHITE);
            detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            addDetailField(detailsPanel, gbc, 0, "Item Name:", itemName);
            addDetailField(detailsPanel, gbc, 1, "Category:", category);
            addDetailField(detailsPanel, gbc, 2, "Status:", status);
            addDetailField(detailsPanel, gbc, 3, "Date Reported:", date);
            addDetailField(detailsPanel, gbc, 4, "Location:", location);
            addDetailField(detailsPanel, gbc, 5, "Reported By:", reportedBy);
            
            gbc.gridx = 0;
            gbc.gridy = 6;
            JLabel descLabel = new JLabel("Description:");
            descLabel.setFont(new Font("Arial", Font.BOLD, 14));
            detailsPanel.add(descLabel, gbc);
            
            gbc.gridy = 7;
            gbc.gridwidth = 2;
            JTextArea descArea = new JTextArea(selectedItem.getDescription());
            descArea.setFont(new Font("Arial", Font.PLAIN, 14));
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            descArea.setEditable(false);
            JScrollPane descScroll = new JScrollPane(descArea);
            descScroll.setPreferredSize(new Dimension(400, 100));
            detailsPanel.add(descScroll, gbc);
            
            detailsDialog.add(detailsPanel);
            detailsDialog.setVisible(true);
        }
    }
    
    private void addDetailField(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(fieldLabel, gbc);
        
        gbc.gridx = 1;
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(valueLabel, gbc);
    }
}