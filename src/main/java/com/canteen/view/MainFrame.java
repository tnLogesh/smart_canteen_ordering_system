package com.canteen.view;

import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    public MainFrame(User user) {
        setTitle("Smart Canteen System - Welcome " + user.getUsername());
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel customerPanel = new CustomerPanel(user);
        JPanel adminPanel = new AdminPanel(); // <-- Use the new AdminPanel

        mainPanel.add(customerPanel, "CUSTOMER");
        mainPanel.add(adminPanel, "ADMIN");

        add(mainPanel);

        cardLayout.show(mainPanel, user.getRole().toString());
    }
}