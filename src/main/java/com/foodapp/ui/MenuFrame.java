package com.foodapp.ui;

import com.foodapp.dao.MenuItemDAO;
import com.foodapp.model.Cart;
import com.foodapp.model.MenuItem;
import com.foodapp.model.Restaurant;
import com.foodapp.util.*;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MenuFrame extends JFrame {

    private final Restaurant restaurant;
    private JPanel itemsPanel;
    private JLabel cartSummaryLabel;
    private JPanel cartBar;

    public MenuFrame(Restaurant restaurant) {
        this.restaurant = restaurant;
        setTitle("FoodExpress - " + restaurant.getName());
        setSize(950, 750);
        setMinimumSize(new Dimension(760, 560));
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

        itemsPanel = new JPanel();
        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(16, 26, 16, 26));

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        center.add(scroll, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
        add(buildCartBar(), BorderLayout.SOUTH);

        loadMenu();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));

        JButton back = new JButton("← Back to Restaurants");
        back.setFont(UITheme.bold());
        back.setForeground(Color.WHITE);
        back.setContentAreaFilled(false);
        back.setBorderPainted(false);
        back.setFocusPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> { new DashboardFrame().setVisible(true); dispose(); });

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        Font nameFont = new Font(UITheme.FONT_FAMILY, Font.BOLD, 20);
        JLabel name = new JLabel(EmojiText.html(restaurant.getImageEmoji() + "  " + restaurant.getName(), nameFont));
        name.setFont(nameFont);
        name.setForeground(Color.WHITE);
        JLabel meta = new JLabel(EmojiText.html(restaurant.getCuisineType() + "   •   ⭐ " + restaurant.getRating() +
                "   •   🕒 " + restaurant.getDeliveryTimeMin() + " mins", UITheme.small()));
        meta.setFont(UITheme.small());
        meta.setForeground(new Color(255, 255, 255, 230));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(name);
        titlePanel.add(meta);

        header.add(back, BorderLayout.WEST);
        header.add(titlePanel, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildCartBar() {
        cartBar = new JPanel(new BorderLayout());
        cartBar.setBackground(UITheme.TEXT_PRIMARY);
        cartBar.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));

        cartSummaryLabel = new JLabel("Your cart is empty");
        cartSummaryLabel.setFont(UITheme.bold());
        cartSummaryLabel.setForeground(Color.WHITE);

        RoundedButton viewCartBtn = new RoundedButton("View Cart →", UITheme.ACCENT, UITheme.ACCENT.darker(), Color.WHITE);
        viewCartBtn.addActionListener(e -> { new CartFrame().setVisible(true); dispose(); });

        cartBar.add(cartSummaryLabel, BorderLayout.WEST);
        cartBar.add(viewCartBtn, BorderLayout.EAST);
        updateCartBar();
        return cartBar;
    }

    private void updateCartBar() {
        Cart cart = Cart.getInstance();
        if (cart.isEmpty()) {
            cartSummaryLabel.setText("Your cart is empty");
        } else {
            cartSummaryLabel.setText(String.format("%d item(s) in cart  •  ₹%.2f", cart.getItemCount(), cart.getSubtotal()));
        }
    }

    private void loadMenu() {
        itemsPanel.removeAll();
        try {
            MenuItemDAO dao = new MenuItemDAO();
            List<MenuItem> items = dao.getByRestaurant(restaurant.getRestaurantId());
            Map<String, java.util.List<MenuItem>> byCategory = new LinkedHashMap<>();
            for (MenuItem m : items) {
                byCategory.computeIfAbsent(m.getCategory(), k -> new java.util.ArrayList<>()).add(m);
            }
            if (items.isEmpty()) {
                JLabel empty = new JLabel("No menu items available right now.");
                empty.setFont(UITheme.body());
                itemsPanel.add(empty);
            }
            for (Map.Entry<String, java.util.List<MenuItem>> entry : byCategory.entrySet()) {
                JLabel catLabel = new JLabel(entry.getKey());
                catLabel.setFont(UITheme.h3());
                catLabel.setForeground(UITheme.TEXT_PRIMARY);
                catLabel.setBorder(BorderFactory.createEmptyBorder(14, 0, 8, 0));
                catLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                itemsPanel.add(catLabel);
                for (MenuItem item : entry.getValue()) {
                    itemsPanel.add(buildItemRow(item));
                    itemsPanel.add(Box.createVerticalStrut(10));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load menu:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private RoundedPanel buildItemRow(MenuItem item) {
        RoundedPanel row = new RoundedPanel(14);
        row.setLayout(new BorderLayout(14, 0));
        row.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        String vegIcon = item.isVeg() ? "🟢" : "🔴";
        JLabel name = new JLabel(EmojiText.html(vegIcon + "  " + item.getName(), UITheme.bold()));
        name.setFont(UITheme.bold());
        name.setForeground(UITheme.TEXT_PRIMARY);

        JLabel desc = new JLabel("<html><div style='width:380px;'>" +
                (item.getDescription() != null ? item.getDescription() : "") + "</div></html>");
        desc.setFont(UITheme.small());
        desc.setForeground(UITheme.TEXT_SECONDARY);

        JLabel price = new JLabel(String.format("₹%.2f", item.getPrice()));
        price.setFont(UITheme.bold());
        price.setForeground(UITheme.TEXT_PRIMARY);
        price.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        price.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(name);
        textPanel.add(desc);
        textPanel.add(price);

        SpinnerNumberModel model = new SpinnerNumberModel(1, 1, 20, 1);
        JSpinner qtySpinner = new JSpinner(model);
        qtySpinner.setPreferredSize(new Dimension(60, 34));

        RoundedButton addBtn = new RoundedButton("Add to Cart");
        addBtn.addActionListener(e -> {
            int qty = (Integer) qtySpinner.getValue();
            Cart.getInstance().addItem(restaurant, item, qty);
            updateCartBar();
            addBtn.setText("Added ✓");
            Timer t = new Timer(900, ev -> addBtn.setText("Add to Cart"));
            t.setRepeats(false);
            t.start();
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(qtySpinner);
        controls.add(addBtn);

        row.add(textPanel, BorderLayout.CENTER);
        row.add(controls, BorderLayout.EAST);
        return row;
    }
}
