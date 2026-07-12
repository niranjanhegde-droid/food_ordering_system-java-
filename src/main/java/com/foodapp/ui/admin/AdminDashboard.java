package com.foodapp.ui.admin;

import com.foodapp.ui.LoginFrame;
import com.foodapp.util.EmojiText;
import com.foodapp.util.SessionManager;
import com.foodapp.util.UITheme;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        setTitle("FoodExpress - Admin Panel");
        setSize(1150, 780);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open full screen
        setMinimumSize(getSize());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.bold());
        tabs.addTab(EmojiText.html("🏨  Restaurants", UITheme.bold()), new ManageRestaurantsPanel());
        tabs.addTab(EmojiText.html("📋  Menu Items", UITheme.bold()), new ManageMenuPanel());
        tabs.addTab(EmojiText.html("📦  Orders", UITheme.bold()), new ManageOrdersPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));

        Font titleFont = new Font(UITheme.FONT_FAMILY, Font.BOLD, 20);
        JLabel title = new JLabel(EmojiText.html("🛠️  FoodExpress Admin Panel", titleFont));
        title.setFont(titleFont);
        title.setForeground(Color.WHITE);

        String name = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getFullName() : "Admin";
        JLabel who = new JLabel("Logged in as " + name);
        who.setFont(UITheme.small());
        who.setForeground(new Color(255, 255, 255, 230));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        who.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(title);
        left.add(who);

        JButton logoutBtn = new JButton(EmojiText.html("🚪 Logout", UITheme.bold()));
        logoutBtn.setFont(UITheme.bold());
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            SessionManager.logout();
            new LoginFrame().setVisible(true);
            dispose();
        });

        header.add(left, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        return header;
    }
}
