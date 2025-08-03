package com.canteen.view;

import com.canteen.util.QRCodeGenerator;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class PaymentDialog extends JDialog {
    private boolean paymentConfirmed = false;

    // Replace the existing constructor with this one
    public PaymentDialog(JFrame parent, double amount, String upiId) {
        super(parent, "Complete Your Payment", true);
        setSize(400, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        try {
            String orderNote = "Canteen Order";
            // --- THIS IS THE ONLY LINE THAT CHANGED ---
            String upiUrl = String.format("upi://pay?pa=%s&pn=Canteen&am=%.2f&cu=INR&tn=%s",
                    upiId, amount, URLEncoder.encode(orderNote, "UTF-8"));

            BufferedImage qrImage = QRCodeGenerator.generateQRCodeImage(upiUrl, 300, 300);
            JLabel qrCodeLabel = new JLabel(new ImageIcon(qrImage));
            add(qrCodeLabel, BorderLayout.CENTER);

        } catch (Exception e) {
            e.printStackTrace();
            add(new JLabel("Error: Could not generate payment QR code."), BorderLayout.CENTER);
        }

        JLabel amountLabel = new JLabel(String.format("Scan to pay: ₹%.2f", amount), SwingConstants.CENTER);
        amountLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(amountLabel, BorderLayout.NORTH);

        JButton confirmButton = new JButton("I Have Completed the Payment");
        confirmButton.setFont(new Font("Arial", Font.BOLD, 16));
        confirmButton.addActionListener(e -> {
            paymentConfirmed = true;
            dispose();
        });
        add(confirmButton, BorderLayout.SOUTH);
    }

    public boolean isPaymentConfirmed() {
        return paymentConfirmed;
    }
}