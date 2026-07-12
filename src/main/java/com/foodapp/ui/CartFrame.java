package com.foodapp.ui;

import com.foodapp.model.Cart;
import com.foodapp.model.CartItem;
import com.foodapp.model.Restaurant;
import com.foodapp.util.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CartFrame extends JFrame {

    private JPanel itemsPanel;
    private JLabel subtotalLabel, taxLabel, deliveryLabel, totalLabel;
    private RoundedButton checkoutBtn;

    public CartFrame() {
        setTitle("FoodExpress - Your Cart");
        setSize(700, 750);
        setMinimumSize(new Dimension(560, 560));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open full screen
        setMinimumSize(getSize());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                new DashboardFrame().setVisible(true);
                dispose();
            }
        });
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(16, 26, 16, 26));

        itemsPanel = new JPanel();
        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        center.add(scroll, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
        add(buildSummaryBar(), BorderLayout.SOUTH);

        refresh();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));

        JButton back = new JButton("← Continue Shopping");
        back.setFont(UITheme.bold());
        back.setForeground(Color.WHITE);
        back.setContentAreaFilled(false);
        back.setBorderPainted(false);
        back.setFocusPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> {
            Restaurant r = Cart.getInstance().getRestaurant();
            if (r != null) new MenuFrame(r).setVisible(true);
            else new DashboardFrame().setVisible(true);
            dispose();
        });

        Font titleFont = new Font(UITheme.FONT_FAMILY, Font.BOLD, 20);
        JLabel title = new JLabel(EmojiText.html("🛒 Your Cart", titleFont));
        title.setFont(titleFont);
        title.setForeground(Color.WHITE);

        header.add(back, BorderLayout.WEST);
        header.add(title, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSummaryBar() {
        RoundedPanel bar = new RoundedPanel(0);
        bar.setCardBackground(Color.WHITE);
        bar.setLayout(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(16, 26, 16, 26));

        JPanel breakdown = new JPanel();
        breakdown.setOpaque(false);
        breakdown.setLayout(new BoxLayout(breakdown, BoxLayout.Y_AXIS));

        subtotalLabel = summaryLine("Subtotal");
        taxLabel = summaryLine("Tax (5%)");
        deliveryLabel = summaryLine("Delivery Fee");
        totalLabel = summaryLine("Total");
        totalLabel.setFont(UITheme.h3());

        breakdown.add(subtotalLabel);
        breakdown.add(taxLabel);
        breakdown.add(deliveryLabel);
        breakdown.add(Box.createVerticalStrut(6));
        breakdown.add(new JSeparator());
        breakdown.add(Box.createVerticalStrut(6));
        breakdown.add(totalLabel);

        checkoutBtn = new RoundedButton("Proceed to Checkout →");
        checkoutBtn.setPreferredSize(new Dimension(220, 46));
        checkoutBtn.addActionListener(e -> {
            if (Cart.getInstance().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your cart is empty. Add some items first!",
                        "Empty Cart", JOptionPane.WARNING_MESSAGE);
                return;
            }
            new CheckoutFrame().setVisible(true);
            dispose();
        });

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(checkoutBtn);

        bar.add(breakdown, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JLabel summaryLine(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.body());
        l.setForeground(UITheme.TEXT_PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void refresh() {
        itemsPanel.removeAll();
        Cart cart = Cart.getInstance();
        List<CartItem> items = cart.getItems();

        if (items.isEmpty()) {
            JLabel empty = new JLabel("Your cart is empty. Browse restaurants to add items!");
            empty.setFont(UITheme.body());
            empty.setForeground(UITheme.TEXT_SECONDARY);
            itemsPanel.add(empty);
        } else {
            Restaurant r = cart.getRestaurant();
            JLabel restName = new JLabel("Ordering from: " + (r != null ? r.getName() : ""));
            restName.setFont(UITheme.h3());
            restName.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
            restName.setAlignmentX(Component.LEFT_ALIGNMENT);
            itemsPanel.add(restName);

            for (CartItem ci : items) {
                itemsPanel.add(buildCartRow(ci));
                itemsPanel.add(Box.createVerticalStrut(10));
            }
        }

        double subtotal = cart.getSubtotal();
        double tax = round(subtotal * 0.05);
        double delivery = items.isEmpty() ? 0 : 40.0;
        double total = round(subtotal + tax + delivery);

        subtotalLabel.setText(String.format("Subtotal: ₹%.2f", subtotal));
        taxLabel.setText(String.format("Tax (5%%): ₹%.2f", tax));
        deliveryLabel.setText(String.format("Delivery Fee: ₹%.2f", delivery));
        totalLabel.setText(String.format("Total: ₹%.2f", total));
        checkoutBtn.setEnabled(!items.isEmpty());

        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private RoundedPanel buildCartRow(CartItem ci) {
        RoundedPanel row = new RoundedPanel(14);
        row.setLayout(new BorderLayout(14, 0));
        row.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = new JLabel(ci.getMenuItem().getName());
        name.setFont(UITheme.bold());

        JLabel price = new JLabel(String.format("₹%.2f each", ci.getMenuItem().getPrice()));
        price.setFont(UITheme.small());
        price.setForeground(UITheme.TEXT_SECONDARY);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        price.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(name);
        textPanel.add(price);

        SpinnerNumberModel model = new SpinnerNumberModel(ci.getQuantity(), 1, 20, 1);
        JSpinner qtySpinner = new JSpinner(model);
        qtySpinner.setPreferredSize(new Dimension(60, 32));
        qtySpinner.addChangeListener(e -> {
            Cart.getInstance().updateQuantity(ci.getMenuItem().getItemId(), (Integer) qtySpinner.getValue());
            refresh();
        });

        JButton removeBtn = new JButton("✕");
        removeBtn.setForeground(UITheme.DANGER);
        removeBtn.setFont(UITheme.bold());
        removeBtn.setContentAreaFilled(false);
        removeBtn.setBorderPainted(false);
        removeBtn.setFocusPainted(false);
        removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeBtn.addActionListener(e -> {
            Cart.getInstance().removeItem(ci.getMenuItem().getItemId());
            refresh();
        });

        JLabel lineTotal = new JLabel(String.format("₹%.2f", ci.getLineTotal()));
        lineTotal.setFont(UITheme.bold());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);
        controls.add(qtySpinner);
        controls.add(lineTotal);
        controls.add(removeBtn);

        row.add(textPanel, BorderLayout.CENTER);
        row.add(controls, BorderLayout.EAST);
        return row;
    }
}
