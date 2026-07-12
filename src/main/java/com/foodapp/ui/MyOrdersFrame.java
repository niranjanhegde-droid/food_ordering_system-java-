package com.foodapp.ui;

import com.foodapp.dao.OrderDAO;
import com.foodapp.model.Order;
import com.foodapp.util.*;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

public class MyOrdersFrame extends JFrame {

    private JPanel ordersPanel;

    public MyOrdersFrame() {
        setTitle("FoodExpress - My Orders");
        setSize(850, 750);
        setMinimumSize(new Dimension(700, 560));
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

        ordersPanel = new JPanel();
        ordersPanel.setOpaque(false);
        ordersPanel.setLayout(new BoxLayout(ordersPanel, BoxLayout.Y_AXIS));
        ordersPanel.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        JScrollPane scroll = new JScrollPane(ordersPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        loadOrders();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));

        JButton back = new JButton("← Back to Home");
        back.setFont(UITheme.bold());
        back.setForeground(Color.WHITE);
        back.setContentAreaFilled(false);
        back.setBorderPainted(false);
        back.setFocusPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> { new DashboardFrame().setVisible(true); dispose(); });

        Font titleFont = new Font(UITheme.FONT_FAMILY, Font.BOLD, 20);
        JLabel title = new JLabel(EmojiText.html("📦 My Orders", titleFont));
        title.setFont(titleFont);
        title.setForeground(Color.WHITE);

        header.add(back, BorderLayout.WEST);
        header.add(title, BorderLayout.EAST);
        return header;
    }

    private void loadOrders() {
        ordersPanel.removeAll();
        try {
            OrderDAO dao = new OrderDAO();
            List<Order> orders = dao.getOrdersByUser(SessionManager.getCurrentUser().getUserId());
            if (orders.isEmpty()) {
                JLabel empty = new JLabel("You haven't placed any orders yet.");
                empty.setFont(UITheme.body());
                empty.setForeground(UITheme.TEXT_SECONDARY);
                ordersPanel.add(empty);
            } else {
                for (Order o : orders) {
                    ordersPanel.add(buildOrderCard(o));
                    ordersPanel.add(Box.createVerticalStrut(14));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load orders:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        ordersPanel.revalidate();
        ordersPanel.repaint();
    }

    private RoundedPanel buildOrderCard(Order o) {
        RoundedPanel card = new RoundedPanel(14);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel titleLabel = new JLabel("Order #" + o.getOrderId() + " • " + o.getRestaurantName());
        titleLabel.setFont(UITheme.h3());

        String dateStr = o.getOrderDate() != null
                ? new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(o.getOrderDate()) : "";
        JLabel dateLabel = new JLabel(dateStr);
        dateLabel.setFont(UITheme.small());
        dateLabel.setForeground(UITheme.TEXT_SECONDARY);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(titleLabel);
        titlePanel.add(dateLabel);

        JLabel statusBadge = statusBadge(o.getOrderStatus());

        topRow.add(titlePanel, BorderLayout.WEST);
        topRow.add(statusBadge, BorderLayout.EAST);

        StringBuilder itemsSummary = new StringBuilder();
        for (int i = 0; i < o.getItems().size(); i++) {
            if (i > 0) itemsSummary.append(", ");
            itemsSummary.append(o.getItems().get(i).getQuantity()).append("x ").append(o.getItems().get(i).getItemName());
        }
        JLabel itemsLabel = new JLabel("<html><div style='width:520px;'>" + itemsSummary + "</div></html>");
        itemsLabel.setFont(UITheme.small());
        itemsLabel.setForeground(UITheme.TEXT_SECONDARY);

        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);

        JLabel totalLabel = new JLabel(String.format("Total: ₹%.2f  •  %s  •  %s",
                o.getTotalAmount(), o.getPaymentMethod(), o.getPaymentStatus()));
        totalLabel.setFont(UITheme.bold());

        RoundedButton trackBtn = new RoundedButton("Track Order", UITheme.ACCENT, UITheme.ACCENT.darker(), Color.WHITE);
        trackBtn.addActionListener(e -> showTrackingDialog(o));

        bottomRow.add(totalLabel, BorderLayout.WEST);
        bottomRow.add(trackBtn, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(itemsLabel, BorderLayout.NORTH);
        center.add(bottomRow, BorderLayout.SOUTH);

        card.add(topRow, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JLabel statusBadge(String status) {
        JLabel badge = new JLabel(" " + prettyStatus(status) + " ");
        badge.setFont(UITheme.small());
        badge.setOpaque(true);
        badge.setForeground(Color.WHITE);
        badge.setBackground(colorForStatus(status));
        badge.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return badge;
    }

    private String prettyStatus(String status) {
        if (status == null) return "PLACED";
        return status.replace("_", " ");
    }

    private Color colorForStatus(String status) {
        if (status == null) return UITheme.TEXT_SECONDARY;
        switch (status) {
            case "PLACED": return UITheme.WARNING;
            case "PREPARING": return UITheme.ACCENT;
            case "OUT_FOR_DELIVERY": return new Color(0x1E88E5);
            case "DELIVERED": return UITheme.SUCCESS;
            case "CANCELLED": return UITheme.DANGER;
            default: return UITheme.TEXT_SECONDARY;
        }
    }

    private void showTrackingDialog(Order o) {
        String[] stages = {"PLACED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED"};
        int currentIndex = java.util.Arrays.asList(stages).indexOf(o.getOrderStatus());
        StringBuilder sb = new StringBuilder("<html><div style='width:280px;'>");
        if ("CANCELLED".equals(o.getOrderStatus())) {
            sb.append("<b style='color:#D32F2F;'>This order was cancelled.</b>");
        } else {
            for (int i = 0; i < stages.length; i++) {
                String mark = (i <= currentIndex) ? "✅" : "⬜";
                sb.append("<span style='font-family:").append(EmojiText.EMOJI_FONT_FAMILY).append(";'>")
                  .append(mark).append("</span>")
                  .append(" ").append(stages[i].replace("_", " ")).append("<br>");
            }
        }
        sb.append("</div></html>");
        JOptionPane.showMessageDialog(this, sb.toString(),
                "Tracking Order #" + o.getOrderId(), JOptionPane.INFORMATION_MESSAGE);
    }
}
