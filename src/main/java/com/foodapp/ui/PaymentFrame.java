package com.foodapp.ui;

import com.foodapp.dao.OrderDAO;
import com.foodapp.model.Cart;
import com.foodapp.model.CartItem;
import com.foodapp.model.Order;
import com.foodapp.util.EmojiText;
import com.foodapp.util.RoundedButton;
import com.foodapp.util.RoundedPanel;
import com.foodapp.util.SessionManager;
import com.foodapp.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Simulates a payment gateway (card/UPI/COD) with a short "processing" animation,
 * then generates a fake transaction ID and persists the order to the database.
 * No real money or external payment network is involved.
 */
public class PaymentFrame extends JFrame {

    private final String deliveryAddress;
    private final String paymentMethod;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private RoundedButton cancelBtn;
    private SwingWorker<Order, Void> worker;
    private volatile boolean cancelled = false;

    public PaymentFrame(String deliveryAddress, String paymentMethod) {
        this.deliveryAddress = deliveryAddress;
        this.paymentMethod = paymentMethod;

        setTitle("FoodExpress - Processing Payment");
        setSize(480, 380);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open full screen
        setMinimumSize(getSize());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                cancelAndGoBack();
            }
        });
        setResizable(true);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new GridBagLayout());

        add(buildCard());
        startProcessing();
    }

    /** Cancels the in-flight payment (if any) and returns to Checkout instead of exiting the whole app. */
    private void cancelAndGoBack() {
        cancelled = true;
        if (worker != null && !worker.isDone()) {
            worker.cancel(true);
        }
        dispose();
        new CheckoutFrame().setVisible(true);
    }

    private RoundedPanel buildCard() {
        RoundedPanel card = new RoundedPanel(18);
        card.setPreferredSize(new Dimension(380, 260));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel step = new JLabel("STEP 3 OF 3 · PAYMENT");
        step.setFont(UITheme.small());
        step.setForeground(UITheme.ACCENT);
        step.setAlignmentX(Component.CENTER_ALIGNMENT);

        Font iconFont = new Font(UITheme.FONT_FAMILY, Font.PLAIN, 48);
        JLabel icon = new JLabel(EmojiText.html(iconFor(paymentMethod), iconFont));
        icon.setFont(iconFont);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        icon.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        statusLabel = new JLabel("Processing your " + labelFor(paymentMethod) + " payment...");
        statusLabel.setFont(UITheme.h3());
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressBar.setMaximumSize(new Dimension(260, 10));
        progressBar.setForeground(UITheme.PRIMARY);

        JLabel note = new JLabel("<html><div style='text-align:center; width:260px;'>Once confirmed you'll land on your order summary and receipt — next up, Order Confirmed.</div></html>");
        note.setFont(UITheme.small());
        note.setForeground(UITheme.TEXT_SECONDARY);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);
        note.setHorizontalAlignment(SwingConstants.CENTER);
        note.setBorder(BorderFactory.createEmptyBorder(14, 0, 16, 0));

        cancelBtn = new RoundedButton("Cancel", UITheme.BORDER, UITheme.BORDER.darker(), UITheme.TEXT_PRIMARY);
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> cancelAndGoBack());

        card.add(step);
        card.add(icon);
        card.add(statusLabel);
        card.add(progressBar);
        card.add(note);
        card.add(cancelBtn);
        return card;
    }

    private String iconFor(String method) {
        switch (method) {
            case "CARD": return "💳";
            case "UPI": return "📱";
            default: return "💵";
        }
    }

    private String labelFor(String method) {
        switch (method) {
            case "CARD": return "card";
            case "UPI": return "UPI";
            default: return "cash-on-delivery";
        }
    }

    private void startProcessing() {
        worker = new SwingWorker<>() {
            @Override
            protected Order doInBackground() throws Exception {
                Thread.sleep(1800); // simulated gateway round-trip
                return placeOrder();
            }

            @Override
            protected void done() {
                if (cancelled || isCancelled()) {
                    return; // user already navigated away via Cancel / window close
                }
                cancelBtn.setEnabled(false);
                try {
                    Order order = get();
                    Cart.getInstance().clear();
                    dispose();
                    new OrderSuccessFrame(order).setVisible(true);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(PaymentFrame.this,
                            "Payment could not be completed:\n" + cause.getMessage(),
                            "Payment Failed", JOptionPane.ERROR_MESSAGE);
                    dispose();
                    new CheckoutFrame().setVisible(true);
                }
            }
        };
        worker.execute();
    }

    private Order placeOrder() throws SQLException {
        Cart cart = Cart.getInstance();
        double subtotal = round(cart.getSubtotal());
        double tax = round(subtotal * 0.05);
        double delivery = 40.0;
        double total = round(subtotal + tax + delivery);

        Order order = new Order();
        order.setUserId(SessionManager.getCurrentUser().getUserId());
        order.setRestaurantId(cart.getRestaurant().getRestaurantId());
        order.setRestaurantName(cart.getRestaurant().getName());
        order.setDeliveryAddress(deliveryAddress);
        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setDeliveryFee(delivery);
        order.setTotalAmount(total);
        order.setPaymentMethod(paymentMethod);
        order.setTransactionId(generateTransactionId());
        order.setPaymentStatus("COD".equals(paymentMethod) ? "PENDING" : "PAID");
        order.setOrderStatus("PLACED");

        OrderDAO dao = new OrderDAO();
        int orderId = dao.placeOrder(order, cart.getItems());
        Order saved = dao.getOrderById(orderId);
        return saved;
    }

    private String generateTransactionId() {
        return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase();
    }

    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
