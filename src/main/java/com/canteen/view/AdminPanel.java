package com.canteen.view;

import com.canteen.dao.MenuItemDAO;
import com.canteen.dao.OrderDAO;
import com.canteen.model.MenuItem;
import com.canteen.model.Order;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class AdminPanel extends JPanel {
    private JTable ordersTable;
    private DefaultTableModel orderTableModel;
    private JButton markReadyButton;
    private Timer timer;

    public AdminPanel() {
        setLayout(new BorderLayout());
        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel liveOrdersPanel = createLiveOrdersPanel();
        tabbedPane.addTab("Live Orders & Verification", liveOrdersPanel);

        JPanel menuManagementPanel = createMenuManagementPanel();
        tabbedPane.addTab("Menu Management", menuManagementPanel);

        add(tabbedPane, BorderLayout.CENTER);
        startOrderRefreshTimer();
    }

    // Replace the entire old method with this one
    private JPanel createLiveOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- NEW: A table for order details ---
        DefaultTableModel orderDetailsTableModel = new DefaultTableModel(new Object[]{"Item Name", "Quantity"}, 0);
        JTable orderDetailsTable = new JTable(orderDetailsTableModel);
        JScrollPane detailsScrollPane = new JScrollPane(orderDetailsTable);
        detailsScrollPane.setBorder(BorderFactory.createTitledBorder("Details for Selected Order"));

        // --- The main orders table (as before) ---
        orderTableModel = new DefaultTableModel(new Object[]{"Token ID", "User ID", "Time", "Status"}, 0);
        ordersTable = new JTable(orderTableModel);
        JScrollPane ordersScrollPane = new JScrollPane(ordersTable);
        ordersScrollPane.setBorder(BorderFactory.createTitledBorder("Live Order Queue"));

        // --- NEW: Use a JSplitPane to show both tables ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, ordersScrollPane, detailsScrollPane);
        splitPane.setResizeWeight(0.6); // Give more space to the main orders table initially
        panel.add(splitPane, BorderLayout.CENTER);

        // --- Controls Panel (as before) ---
        JPanel controlsPanel = new JPanel(new BorderLayout());
        JPanel readyButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        markReadyButton = new JButton("Mark Selected as Ready");
        readyButtonPanel.add(markReadyButton);
        controlsPanel.add(readyButtonPanel, BorderLayout.NORTH);

        JPanel verificationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        verificationPanel.setBorder(BorderFactory.createTitledBorder("Complete Order"));
        verificationPanel.add(new JLabel("Enter Token ID:"));
        JTextField verifyOrderIdField = new JTextField(10);
        verificationPanel.add(verifyOrderIdField);
        JButton verifyButton = new JButton("Verify & Complete");
        verificationPanel.add(verifyButton);
        controlsPanel.add(verificationPanel, BorderLayout.SOUTH);

        panel.add(controlsPanel, BorderLayout.SOUTH);

        // --- NEW: Add a listener to the ordersTable ---
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && ordersTable.getSelectedRow() != -1) {
                int selectedRow = ordersTable.getSelectedRow();
                int orderId = (int) orderTableModel.getValueAt(selectedRow, 0);

                // Fetch and display details for the selected order
                OrderDAO dao = new OrderDAO();
                Map<String, Integer> details = dao.getOrderDetails(orderId);

                // Clear previous details
                orderDetailsTableModel.setRowCount(0);
                // Populate with new details
                for (Map.Entry<String, Integer> entry : details.entrySet()) {
                    orderDetailsTableModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
                }
            }
        });

        // Add Listeners for the buttons
        markReadyButton.addActionListener(e -> markOrderAsReady());
        verifyButton.addActionListener(e -> completeOrder(verifyOrderIdField.getText()));

        loadOrders(); // Initial load
        return panel;
    }

    // --- Panel for Menu Management ---
    private JPanel createMenuManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultTableModel menuTableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Category", "Price", "Stock"}, 0);
        JTable allItemsTable = new JTable(menuTableModel);
        panel.add(new JScrollPane(allItemsTable), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Item Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = new JTextField(15);
        idField.setEditable(false);
        JTextField nameField = new JTextField(15);
        JTextField categoryField = new JTextField(15);
        JTextField priceField = new JTextField(15);
        JTextField stockField = new JTextField(15);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; formPanel.add(categoryField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; formPanel.add(priceField, gbc);
        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Stock:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; formPanel.add(stockField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add New");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        panel.add(formPanel, BorderLayout.EAST);

        // --- Logic for Menu Management ---
        MenuItemDAO dao = new MenuItemDAO();

        Runnable loadData = () -> {
            menuTableModel.setRowCount(0);
            for (MenuItem item : dao.getAllMenuItems()) {
                menuTableModel.addRow(new Object[]{item.getItemId(), item.getName(), item.getCategory(), item.getPrice(), item.getQuantityInStock()});
            }
        };
        loadData.run();

        // --- NEW: Add a listener to the table to populate the form when a row is clicked ---
        allItemsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && allItemsTable.getSelectedRow() != -1) {
                int selectedRow = allItemsTable.getSelectedRow();
                idField.setText(menuTableModel.getValueAt(selectedRow, 0).toString());
                nameField.setText(menuTableModel.getValueAt(selectedRow, 1).toString());
                categoryField.setText(menuTableModel.getValueAt(selectedRow, 2).toString());
                priceField.setText(menuTableModel.getValueAt(selectedRow, 3).toString());
                stockField.setText(menuTableModel.getValueAt(selectedRow, 4).toString());
            }
        });

        addButton.addActionListener(e -> {
            try {
                MenuItem item = new MenuItem(0, nameField.getText(), Double.parseDouble(priceField.getText()), categoryField.getText(), Integer.parseInt(stockField.getText()));
                if (dao.addMenuItem(item)) {
                    JOptionPane.showMessageDialog(panel, "Item added successfully!");
                    loadData.run();
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to add item.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please enter valid numbers for Price and Stock.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // --- IMPLEMENTED: Update Button Logic ---
        updateButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                MenuItem item = new MenuItem(id, nameField.getText(), Double.parseDouble(priceField.getText()), categoryField.getText(), Integer.parseInt(stockField.getText()));
                if (dao.updateMenuItem(item)) {
                    JOptionPane.showMessageDialog(panel, "Item updated successfully!");
                    loadData.run();
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to update item.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please select an item and enter valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // --- IMPLEMENTED: Delete Button Logic ---
        deleteButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                int choice = JOptionPane.showConfirmDialog(panel, "Are you sure you want to delete this item?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    if (dao.deleteMenuItem(id)) {
                        JOptionPane.showMessageDialog(panel, "Item deleted successfully!");
                        loadData.run();
                    } else {
                        JOptionPane.showMessageDialog(panel, "Failed to delete item.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please select an item to delete.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    // --- Action Methods for Live Orders Panel ---
    private void loadOrders() {
        OrderDAO orderDAO = new OrderDAO();
        List<Order> placedOrders = orderDAO.getOrdersByStatus("PLACED");
        List<Order> readyOrders = orderDAO.getOrdersByStatus("READY");
        orderTableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        // Add orders that need action first
        for (Order order : placedOrders) {
            orderTableModel.addRow(new Object[]{order.getOrderId(), order.getUserId(), order.getOrderTimestamp().format(formatter), order.getStatus()});
        }
        // Then add orders that are ready for pickup
        for (Order order : readyOrders) {
            orderTableModel.addRow(new Object[]{order.getOrderId(), order.getUserId(), order.getOrderTimestamp().format(formatter), order.getStatus()});
        }
    }

    private void markOrderAsReady() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (int) orderTableModel.getValueAt(selectedRow, 0);
            String currentStatus = (String) orderTableModel.getValueAt(selectedRow, 3);
            if (!currentStatus.equals("PLACED")) {
                JOptionPane.showMessageDialog(this, "Only orders with 'PLACED' status can be marked as ready.", "Invalid Action", JOptionPane.WARNING_MESSAGE);
                return;
            }

            OrderDAO orderDAO = new OrderDAO();
            if (orderDAO.updateOrderStatus(orderId, "READY")) {
                JOptionPane.showMessageDialog(this, "Order #" + orderId + " marked as READY.");
                loadOrders();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update order status.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order to update.", "No Order Selected", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void completeOrder(String orderIdStr) {
        if (orderIdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Order ID to verify.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            int orderId = Integer.parseInt(orderIdStr);
            OrderDAO orderDAO = new OrderDAO();
            if (orderDAO.completeOrder(orderId)) {
                JOptionPane.showMessageDialog(this, "Order ID " + orderId + " completed!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadOrders();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to complete. Either the Order ID is invalid or the order is not marked as 'READY' yet.", "Verification Failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid Order ID format. Please enter numbers only.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startOrderRefreshTimer() {
        timer = new Timer(15000, e -> loadOrders());
        timer.start();
    }
}