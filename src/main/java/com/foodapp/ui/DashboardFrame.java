package com.foodapp.ui;

import com.foodapp.dao.RestaurantDAO;
import com.foodapp.model.Cart;
import com.foodapp.model.Restaurant;
import com.foodapp.util.*;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DashboardFrame extends JFrame {

    private JPanel restaurantGrid;
    private RoundedTextField searchField;
    private JLabel cartBadge;

    public DashboardFrame() {
        setTitle("FoodExpress - Restaurants near you");
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open full screen
        setMinimumSize(getSize());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(DashboardFrame.this,
                        "Exit FoodExpress?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        loadRestaurants(null);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowActivated(java.awt.event.WindowEvent e) { refreshCartBadge(); }
        });
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));

        Font logoFont = new Font(UITheme.FONT_FAMILY, Font.BOLD, 22);
        JLabel logo = new JLabel(EmojiText.html("🍽️ FoodExpress", logoFont));
        logo.setFont(logoFont);
        logo.setForeground(Color.WHITE);

        String name = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getFullName() : "Guest";
        JLabel greeting = new JLabel(EmojiText.html("Hi, " + name.split(" ")[0] + " 👋", UITheme.body()));
        greeting.setFont(UITheme.body());
        greeting.setForeground(new Color(255, 255, 255, 235));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(logo);
        left.add(Box.createVerticalStrut(2));
        left.add(greeting);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        cartBadge = new JLabel();
        JButton cartBtn = flatIconButton("🛒 Cart");
        cartBtn.addActionListener(e -> { new CartFrame().setVisible(true); dispose(); });

        JButton ordersBtn = flatIconButton("📦 My Orders");
        ordersBtn.addActionListener(e -> { new MyOrdersFrame().setVisible(true); dispose(); });

        JButton logoutBtn = flatIconButton("🚪 Logout");
        logoutBtn.addActionListener(e -> {
            SessionManager.logout();
            new LoginFrame().setVisible(true);
            dispose();
        });

        right.add(cartBtn);
        right.add(ordersBtn);
        right.add(logoutBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JButton flatIconButton(String text) {
        JButton b = new JButton(EmojiText.html(text, UITheme.bold()));
        b.setFont(UITheme.bold());
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UITheme.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchField = new RoundedTextField("Search restaurants or cuisines (e.g. Chinese, Pizza)...", 30);
        searchField.addActionListener(e -> loadRestaurants(searchField.getText().trim()));
        RoundedButton searchBtn = new RoundedButton("Search");
        searchBtn.addActionListener(e -> loadRestaurants(searchField.getText().trim()));

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setOpaque(false);
        searchWrap.setPreferredSize(new Dimension(10, 46));
        searchWrap.add(searchField, BorderLayout.CENTER);

        searchRow.add(searchWrap, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);

        JLabel heading = new JLabel("Restaurants for you");
        heading.setFont(UITheme.h2());
        heading.setForeground(UITheme.TEXT_PRIMARY);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 0, 12, 0));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(searchRow, BorderLayout.NORTH);
        top.add(heading, BorderLayout.SOUTH);

        restaurantGrid = new JPanel(new GridLayout(0, 3, 18, 18));
        restaurantGrid.setOpaque(false);

        JScrollPane scroll = new JScrollPane(restaurantGrid);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        body.add(top, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);
        return body;
    }

    private void loadRestaurants(String keyword) {
        restaurantGrid.removeAll();
        try {
            RestaurantDAO dao = new RestaurantDAO();
            List<Restaurant> list = (keyword == null || keyword.isEmpty())
                    ? dao.getAllActive() : dao.search(keyword);
            if (list.isEmpty()) {
                JLabel empty = new JLabel("No restaurants found. Try a different search.");
                empty.setFont(UITheme.body());
                restaurantGrid.setLayout(new FlowLayout(FlowLayout.LEFT));
                restaurantGrid.add(empty);
            } else {
                restaurantGrid.setLayout(new GridLayout(0, 3, 18, 18));
                for (Restaurant r : list) {
                    restaurantGrid.add(buildRestaurantCard(r));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load restaurants:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        restaurantGrid.revalidate();
        restaurantGrid.repaint();
    }

    /** Rotating accent palette so each restaurant's icon badge feels distinct, not one flat grey square. */
    private static final Color[] BADGE_COLORS = {
            new Color(0xFC8019), new Color(0xE23744), new Color(0x2E7D32),
            new Color(0x1E88E5), new Color(0x8E24AA), new Color(0xF2A93B),
            new Color(0x00897B), new Color(0xD81B60)
    };

    private RoundedPanel buildRestaurantCard(Restaurant r) {
        RoundedPanel card = new RoundedPanel(16);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Color badgeColor = BADGE_COLORS[Math.floorMod(r.getName().hashCode(), BADGE_COLORS.length)];

        JPanel badge = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 35));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(64, 64));
        badge.setMaximumSize(new Dimension(64, 64));
        badge.setLayout(new GridBagLayout());
        Font emojiFont = new Font(UITheme.FONT_FAMILY, Font.PLAIN, 32);
        JLabel emoji = new JLabel(EmojiText.html(r.getImageEmoji(), emojiFont));
        emoji.setFont(emojiFont);
        badge.add(emoji);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(badge);

        JLabel name = new JLabel(r.getName());
        name.setFont(UITheme.h3());
        name.setForeground(UITheme.TEXT_PRIMARY);

        JLabel cuisine = new JLabel(r.getCuisineType());
        cuisine.setFont(UITheme.small());
        cuisine.setForeground(UITheme.TEXT_SECONDARY);

        JLabel ratingChip = new JLabel(EmojiText.html(String.format("⭐ %.1f", r.getRating()), UITheme.small()));
        ratingChip.setFont(UITheme.small());
        ratingChip.setForeground(Color.WHITE);
        ratingChip.setOpaque(true);
        ratingChip.setBackground(UITheme.SUCCESS);
        ratingChip.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        JLabel timeChip = new JLabel(EmojiText.html(String.format("🕒 %d mins", r.getDeliveryTimeMin()), UITheme.small()));
        timeChip.setFont(UITheme.small());
        timeChip.setForeground(UITheme.TEXT_SECONDARY);

        JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        metaRow.setOpaque(false);
        metaRow.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        metaRow.add(ratingChip);
        metaRow.add(timeChip);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuisine.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(name);
        textPanel.add(cuisine);
        textPanel.add(metaRow);

        card.add(badgeRow, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                new MenuFrame(r).setVisible(true);
                dispose();
            }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBorderColor(badgeColor);
                card.repaint();
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBorderColor(UITheme.BORDER);
                card.repaint();
            }
        });
        return card;
    }

    private void refreshCartBadge() {
        int count = Cart.getInstance().getItemCount();
        cartBadge.setText(count > 0 ? String.valueOf(count) : "");
    }
}
