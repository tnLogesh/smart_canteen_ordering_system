package com.canteen.view;

// --- MISSING IMPORTS ADDED HERE ---
import com.canteen.dao.MenuItemDAO;
import com.canteen.dao.OrderDAO; // <-- ADDED
import com.canteen.model.MenuItem;
import com.canteen.model.User;
import com.canteen.util.QRCodeGenerator; // <-- ADDED

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage; // <-- ADDED
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.ZoneId;



public class CustomerPanel extends JPanel {
    private JTable menuTable;
    private JTable cartTable;
    private DefaultTableModel menuTableModel;
    private DefaultTableModel cartTableModel;
    private JButton addToCartButton;
    private JButton placeOrderButton;
    private JLabel totalLabel;
    private List<MenuItem> menuItems;
    private List<MenuItem> cartItems = new ArrayList<>();
    private JCheckBox preOrderCheckBox;
    private com.toedter.calendar.JDateChooser fulfillmentDateChooser;

    private User user; // <-- ADDED: To store the logged-in user

    // Replace your existing constructor in CustomerPanel.java with this one.

    public CustomerPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));

        // --- 1. INITIALIZE ALL PANELS FIRST ---
        JPanel menuPanel = new JPanel(new BorderLayout());
        JPanel cartPanel = new JPanel(new BorderLayout());
        JPanel controlsPanel = new JPanel(new FlowLayout());
        JPanel preOrderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel southOfMenuPanel = new JPanel(new BorderLayout());

        // --- 2. SETUP THE MENU PANEL ---
        menuPanel.setBorder(BorderFactory.createTitledBorder("Menu"));
        menuTableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Category", "Price", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        menuTable = new JTable(menuTableModel);
        menuTable.removeColumn(menuTable.getColumnModel().getColumn(0)); // Hide ID column
        menuPanel.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        // --- 3. SETUP THE CART PANEL ---
        cartPanel.setBorder(BorderFactory.createTitledBorder("Your Cart"));
        cartTableModel = new DefaultTableModel(new Object[]{"Name", "Price", "Quantity"}, 0);
        cartTable = new JTable(cartTableModel);
        totalLabel = new JLabel("Total: ₹0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        cartPanel.add(totalLabel, BorderLayout.SOUTH);

        // --- 4. SETUP THE CONTROLS (BUTTONS) ---
        addToCartButton = new JButton("Add Selected to Cart");
        placeOrderButton = new JButton("Place Order");
        controlsPanel.add(addToCartButton);
        controlsPanel.add(placeOrderButton);

        // --- 5. SETUP THE PRE-ORDER SECTION ---
        preOrderPanel.setBorder(BorderFactory.createTitledBorder("Party & Pre-orders"));
        preOrderCheckBox = new JCheckBox("Is this a pre-order for a party?");
        fulfillmentDateChooser = new com.toedter.calendar.JDateChooser();
        fulfillmentDateChooser.setEnabled(false);
        preOrderCheckBox.addActionListener(e -> fulfillmentDateChooser.setEnabled(preOrderCheckBox.isSelected()));
        preOrderPanel.add(preOrderCheckBox);
        preOrderPanel.add(new JLabel("Fulfillment Date:"));
        preOrderPanel.add(fulfillmentDateChooser);

        // --- 6. ASSEMBLE THE BOTTOM OF THE MENU PANEL ---
        southOfMenuPanel.add(preOrderPanel, BorderLayout.NORTH);
        southOfMenuPanel.add(controlsPanel, BorderLayout.SOUTH);
        menuPanel.add(southOfMenuPanel, BorderLayout.SOUTH);

        // --- 7. ADD THE MAIN PANELS TO THE CUSTOMER PANEL'S LAYOUT ---
        add(menuPanel, BorderLayout.CENTER);
        add(cartPanel, BorderLayout.EAST);

        // --- 8. LOAD DATA AND ATTACH LISTENERS ---
        loadMenuItems();
        addListeners();
    }

    private void loadMenuItems() {
        MenuItemDAO menuItemDAO = new MenuItemDAO();
        menuItems = menuItemDAO.getAllMenuItems();
        menuTableModel.setRowCount(0); // Clear existing data
        for (MenuItem item : menuItems) {
            menuTableModel.addRow(new Object[]{item.getItemId(), item.getName(), item.getCategory(), item.getPrice(), item.getQuantityInStock()});
        }
    }

    private void addListeners() {
        addToCartButton.addActionListener(e -> {
            int selectedRow = menuTable.getSelectedRow();
            if (selectedRow >= 0) {
                int itemId = (int) menuTableModel.getValueAt(selectedRow, 0);
                MenuItem selectedItem = menuItems.stream()
                        .filter(item -> item.getItemId() == itemId)
                        .findFirst()
                        .orElse(null);

                if (selectedItem != null) {
                    addToCart(selectedItem);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item from the menu.", "No Item Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Inside the placeOrderButton's listener in CustomerPanel.java

        placeOrderButton.addActionListener(e -> {
            if (cartItems.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your cart is empty.", "Empty Cart", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double totalAmount = cartItems.stream().mapToDouble(MenuItem::getPrice).sum();

            // --- FIX: Declare fulfillmentDate here with a default value ---
            LocalDate fulfillmentDate = LocalDate.now();

            // --- BIRTHDAY DISCOUNT LOGIC ---
            if (preOrderCheckBox.isSelected()) {
                if (fulfillmentDateChooser.getDate() == null) {
                    JOptionPane.showMessageDialog(this, "Please select a fulfillment date for the pre-order.", "Date Missing", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Convert java.util.Date to java.time.LocalDate and assign it
                java.util.Date selectedDate = fulfillmentDateChooser.getDate();
                fulfillmentDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

                // Check if fulfillment date is the user's birthday
                LocalDate userBirthday = user.getDateOfBirth();
                if (userBirthday != null &&
                        fulfillmentDate.getMonthValue() == userBirthday.getMonthValue() &&
                        fulfillmentDate.getDayOfMonth() == userBirthday.getDayOfMonth()) {

                    // Check for bulk order (e.g., over ₹500)
                    if (totalAmount > 500.00) {
                        double discount = totalAmount * 0.15; // 15% discount
                        totalAmount -= discount;
                        JOptionPane.showMessageDialog(this, String.format(
                                        "Happy Birthday! A 15%% party discount has been applied!\nNew Total: ₹%.2f", totalAmount),
                                "Birthday Discount!", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
            // --- END OF DISCOUNT LOGIC ---

            // Now, proceed with the payment simulation
            PaymentDialog paymentDialog = new PaymentDialog((JFrame) SwingUtilities.getWindowAncestor(this), totalAmount, "your-upi-id@okhdfcbank");
            paymentDialog.setVisible(true);

            if (paymentDialog.isPaymentConfirmed()) {
                OrderDAO orderDAO = new OrderDAO();
                // Now the 'fulfillmentDate' variable is accessible here
                int newOrderId = orderDAO.placeOrder(this.user, cartItems, totalAmount, fulfillmentDate);

                if (newOrderId != -1) {
                    JOptionPane.showMessageDialog(this, "Order Placed!\nYour Token ID is: #" + newOrderId, "Success", JOptionPane.INFORMATION_MESSAGE);
                    cartItems.clear();
                    updateCartTable();
                    loadMenuItems();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to place the order.", "Order Failed", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Payment was not confirmed.", "Order Cancelled", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    private void addToCart(MenuItem item) {
        cartItems.add(item);
        updateCartTable();
    }

    private void updateCartTable() {
        cartTableModel.setRowCount(0);
        double total = 0.0;
        for (MenuItem item : cartItems) {
            cartTableModel.addRow(new Object[]{item.getName(), item.getPrice(), 1});
            total += item.getPrice();
        }
        totalLabel.setText(String.format("Total: ₹%.2f", total));
    }
}