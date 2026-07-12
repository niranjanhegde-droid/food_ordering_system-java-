package com.foodapp.ui;

import com.foodapp.dao.UserDAO;
import com.foodapp.model.User;
import com.foodapp.ui.admin.AdminDashboard;
import com.foodapp.util.*;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private RoundedTextField emailField;
    private RoundedPasswordField passwordField;
    private JLabel messageLabel;

    public LoginFrame() {
        setTitle("FoodExpress - Login");
        setSize(1000, 650);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open full screen
        setMinimumSize(getSize());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildBrandPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);
    }

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, UITheme.PRIMARY, 0, getHeight(), UITheme.ACCENT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(380, 0));
        panel.setLayout(new GridBagLayout());

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        Font logoFont = new Font(UITheme.FONT_FAMILY, Font.BOLD, 30);
        JLabel logo = new JLabel(EmojiText.html("🍽️ FoodExpress", logoFont));
        logo.setFont(logoFont);
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("<html><div style='text-align:center; width:230px;'>" +
                "Order from your favorite restaurants,<br>delivered fast &amp; fresh.</div></html>");
        tagline.setFont(UITheme.body());
        tagline.setForeground(new Color(255, 255, 255, 230));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        tagline.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        inner.add(logo);
        inner.add(tagline);
        panel.add(inner);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BACKGROUND);

        RoundedPanel card = new RoundedPanel(18);
        card.setPreferredSize(new Dimension(400, 420));
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(8, 0, 8, 0);

        JLabel title = new JLabel("Welcome back");
        title.setFont(UITheme.h2());
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Login to continue ordering");
        subtitle.setFont(UITheme.body());
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        emailField = new RoundedTextField("Email address", 20);
        passwordField = new RoundedPasswordField("Password", 20);

        RoundedButton loginBtn = new RoundedButton("Login");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin());

        messageLabel = new JLabel(" ");
        messageLabel.setFont(UITheme.small());
        messageLabel.setForeground(UITheme.DANGER);

        JLabel registerLink = new JLabel("<html>New here? <span style='color:#E23744;'><u>Create an account</u></span></html>");
        registerLink.setFont(UITheme.body());
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                new RegisterFrame().setVisible(true);
                dispose();
            }
        });

        JLabel adminHint = new JLabel("Admin demo login: admin@foodexpress.com / admin123");
        adminHint.setFont(UITheme.small());
        adminHint.setForeground(UITheme.TEXT_SECONDARY);

        int row = 0;
        gc.gridy = row++; card.add(title, gc);
        gc.gridy = row++; card.add(subtitle, gc);
        gc.gridy = row++; gc.insets = new Insets(20, 0, 8, 0); card.add(emailField, gc);
        gc.gridy = row++; gc.insets = new Insets(8, 0, 8, 0); card.add(passwordField, gc);
        gc.gridy = row++; gc.insets = new Insets(18, 0, 6, 0); card.add(loginBtn, gc);
        gc.gridy = row++; gc.insets = new Insets(0, 0, 14, 0); card.add(messageLabel, gc);
        gc.gridy = row++; card.add(registerLink, gc);
        gc.gridy = row++; gc.insets = new Insets(30, 0, 0, 0); card.add(adminHint, gc);

        wrapper.add(card);
        return wrapper;
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter both email and password.");
            return;
        }

        try {
            UserDAO dao = new UserDAO();
            User user = dao.login(email, password);
            if (user == null) {
                messageLabel.setText("Invalid email or password.");
                return;
            }
            SessionManager.login(user);
            dispose();
            if (user.isAdmin()) {
                new AdminDashboard().setVisible(true);
            } else {
                new DashboardFrame().setVisible(true);
            }
        } catch (SQLException ex) {
            messageLabel.setText("Database error: " + shortMessage(ex));
        }
    }

    private String shortMessage(SQLException ex) {
        String msg = ex.getMessage();
        if (msg == null) return "connection failed";
        return msg.length() > 80 ? msg.substring(0, 80) + "..." : msg;
    }
}
