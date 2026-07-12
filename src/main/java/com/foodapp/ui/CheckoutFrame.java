package com.foodapp.ui;

import com.foodapp.model.Cart;
import com.foodapp.util.*;

import javax.swing.*;
import java.awt.*;

public class CheckoutFrame extends JFrame {

    private RoundedTextField addressField;
    private JRadioButton cardOption, upiOption, codOption;
    private RoundedTextField cardNumberField, cardExpiryField, cardCvvField, upiIdField;
    private JPanel paymentDetailsPanel;
    private CardLayout paymentCardLayout;

    public CheckoutFrame() {
        setTitle("FoodExpress - Checkout");
        setSize(650, 780);
        setMinimumSize(new Dimension(560, 640));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open full screen
        setMinimumSize(getSize());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                new CartFrame().setVisible(true);
                dispose();
            }
        });
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(buildBody());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));

        JButton back = new JButton("← Back to Cart");
        back.setFont(UITheme.bold());
        back.setForeground(Color.WHITE);
        back.setContentAreaFilled(false);
        back.setBorderPainted(false);
        back.setFocusPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> { new CartFrame().setVisible(true); dispose(); });

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel step = new JLabel("STEP 2 OF 3 · DELIVERY & PAYMENT");
        step.setFont(UITheme.small());
        step.setForeground(new Color(255, 255, 255, 200));
        step.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel title = new JLabel("Checkout");
        title.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.RIGHT_ALIGNMENT);

        titleBox.add(step);
        titleBox.add(title);

        header.add(back, BorderLayout.WEST);
        header.add(titleBox, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setBackground(UITheme.BACKGROUND);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        body.add(sectionCard("Delivery Address", buildAddressPanel()));
        body.add(Box.createVerticalStrut(16));
        body.add(sectionCard("Order Summary", buildSummaryPanel()));
        body.add(Box.createVerticalStrut(16));
        body.add(sectionCard("Payment Method", buildPaymentPanel()));
        return body;
    }

    private RoundedPanel sectionCard(String title, JComponent content) {
        RoundedPanel card = new RoundedPanel(14);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.h3());
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JPanel buildAddressPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        String existingAddress = SessionManager.getCurrentUser() != null ?
                SessionManager.getCurrentUser().getAddress() : "";
        addressField = new RoundedTextField("Delivery address", 30);
        addressField.setText(existingAddress);
        addressField.setPreferredSize(new Dimension(10, 42));
        panel.add(addressField, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        Cart cart = Cart.getInstance();
        for (var ci : cart.getItems()) {
            JLabel line = new JLabel(String.format("%dx %s", ci.getQuantity(), ci.getMenuItem().getName()));
            line.setFont(UITheme.body());
            JLabel amount = new JLabel(String.format("₹%.2f", ci.getLineTotal()));
            amount.setFont(UITheme.body());

            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
            row.add(line, BorderLayout.WEST);
            row.add(amount, BorderLayout.EAST);
            panel.add(row);
        }

        double subtotal = cart.getSubtotal();
        double tax = round(subtotal * 0.05);
        double delivery = 40.0;
        double total = round(subtotal + tax + delivery);

        panel.add(Box.createVerticalStrut(10));
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(8));
        panel.add(totalsRow("Subtotal", subtotal, false));
        panel.add(totalsRow("Tax (5%)", tax, false));
        panel.add(totalsRow("Delivery Fee", delivery, false));
        panel.add(totalsRow("Total Payable", total, true));
        return panel;
    }

    private JPanel totalsRow(String label, double value, boolean bold) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel l = new JLabel(label);
        JLabel v = new JLabel(String.format("₹%.2f", value));
        Font f = bold ? UITheme.h3() : UITheme.body();
        l.setFont(f);
        v.setFont(f);
        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        return row;
    }

    private JPanel buildPaymentPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        ButtonGroup group = new ButtonGroup();
        cardOption = new JRadioButton(EmojiText.html("💳 Credit / Debit Card", UITheme.body()), true);
        upiOption = new JRadioButton(EmojiText.html("📱 UPI", UITheme.body()));
        codOption = new JRadioButton(EmojiText.html("💵 Cash on Delivery", UITheme.body()));
        for (JRadioButton rb : new JRadioButton[]{cardOption, upiOption, codOption}) {
            rb.setOpaque(false);
            rb.setFont(UITheme.body());
            rb.setAlignmentX(Component.LEFT_ALIGNMENT);
            group.add(rb);
        }

        paymentCardLayout = new CardLayout();
        paymentDetailsPanel = new JPanel(paymentCardLayout);
        paymentDetailsPanel.setOpaque(false);
        paymentDetailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        paymentDetailsPanel.add(buildCardDetailsForm(), "CARD");
        paymentDetailsPanel.add(buildUpiDetailsForm(), "UPI");
        paymentDetailsPanel.add(new JPanel() {{ setOpaque(false); }}, "COD");

        cardOption.addActionListener(e -> paymentCardLayout.show(paymentDetailsPanel, "CARD"));
        upiOption.addActionListener(e -> paymentCardLayout.show(paymentDetailsPanel, "UPI"));
        codOption.addActionListener(e -> paymentCardLayout.show(paymentDetailsPanel, "COD"));

        panel.add(cardOption);
        panel.add(Box.createVerticalStrut(6));
        panel.add(upiOption);
        panel.add(Box.createVerticalStrut(6));
        panel.add(codOption);
        panel.add(Box.createVerticalStrut(12));
        panel.add(paymentDetailsPanel);
        return panel;
    }

    private JPanel buildCardDetailsForm() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        cardNumberField = new RoundedTextField("Card Number (16 digits)", 20);
        cardExpiryField = new RoundedTextField("MM/YY", 20);
        cardCvvField = new RoundedTextField("CVV", 20);
        for (RoundedTextField f : new RoundedTextField[]{cardNumberField, cardExpiryField, cardCvvField}) {
            f.setAlignmentX(Component.LEFT_ALIGNMENT);
            f.setMaximumSize(new Dimension(320, 40));
            panel.add(f);
            panel.add(Box.createVerticalStrut(8));
        }
        JLabel note = new JLabel("Demo mode: no real card is charged. Any values work.");
        note.setFont(UITheme.small());
        note.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(note);
        return panel;
    }

    private JPanel buildUpiDetailsForm() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        upiIdField = new RoundedTextField("UPI ID (e.g. name@upi)", 20);
        upiIdField.setAlignmentX(Component.LEFT_ALIGNMENT);
        upiIdField.setMaximumSize(new Dimension(320, 40));
        panel.add(upiIdField);
        panel.add(Box.createVerticalStrut(8));
        JLabel note = new JLabel("Demo mode: no real UPI transaction takes place.");
        note.setFont(UITheme.small());
        note.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(note);
        return panel;
    }

    private JPanel buildFooter() {
        RoundedPanel footer = new RoundedPanel(0);
        footer.setCardBackground(Color.WHITE);
        footer.setLayout(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(16, 26, 16, 26));

        RoundedButton payBtn = new RoundedButton("Continue to Payment →");
        payBtn.setPreferredSize(new Dimension(240, 46));
        payBtn.addActionListener(e -> handleContinue());

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(payBtn);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    private void handleContinue() {
        String address = addressField.getText().trim();
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a delivery address.",
                    "Address Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String method;
        if (cardOption.isSelected()) {
            method = "CARD";
            if (cardNumberField.getText().trim().length() < 12) {
                JOptionPane.showMessageDialog(this, "Please enter a valid card number.",
                        "Invalid Card", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } else if (upiOption.isSelected()) {
            method = "UPI";
            if (!upiIdField.getText().trim().contains("@")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid UPI ID (e.g. name@upi).",
                        "Invalid UPI ID", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } else {
            method = "COD";
        }

        new PaymentFrame(address, method).setVisible(true);
        dispose();
    }

    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
