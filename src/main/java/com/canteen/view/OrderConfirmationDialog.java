package com.canteen.view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class OrderConfirmationDialog extends JDialog {

    public OrderConfirmationDialog(JFrame parent, String orderId, BufferedImage qrImage) {
        super(parent, "Order Confirmed!", true);
        setSize(350, 450);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        ((JPanel)getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Please show this at the counter.", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel qrCodeLabel = new JLabel(new ImageIcon(qrImage));

        // --- THE FIX IS HERE ---
        // We create a new panel for the bottom section
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS)); // Stack components vertically

        JLabel tokenLabel = new JLabel("Your Token ID: #" + orderId, SwingConstants.CENTER);
        tokenLabel.setFont(new Font("Arial", Font.BOLD, 24));
        tokenLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Center align the label

        JButton okButton = new JButton("OK");
        okButton.setAlignmentX(Component.CENTER_ALIGNMENT); // Center align the button
        okButton.addActionListener(e -> dispose());

        // Add a small space between the label and the button
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        bottomPanel.add(tokenLabel);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        bottomPanel.add(okButton);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Now we add the components to the main dialog's layout
        add(titleLabel, BorderLayout.NORTH);
        add(qrCodeLabel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH); // Add the single bottom panel
    }
}