package com.canteen.view;

import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;

// Make sure it extends JFrame to make it a window
public class MainFrame extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    // This is the constructor that LoginFrame needs
    public MainFrame(User user) {
        setTitle("Smart Canteen System - Welcome " + user.getUsername());
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create the actual panels now
        JPanel customerPanel = new CustomerPanel(user);
        JPanel adminPanel = new AdminPanel(); // <-- Use the new AdminPanel

        mainPanel.add(customerPanel, "CUSTOMER");
        mainPanel.add(adminPanel, "ADMIN");

        add(mainPanel);

// Show the correct panel based on the user's role
        cardLayout.show(mainPanel, user.getRole().toString());
    }
}