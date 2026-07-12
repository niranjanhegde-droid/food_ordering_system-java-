package com.foodapp.ui;

import com.foodapp.dao.UserDAO;
import com.foodapp.util.*;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class RegisterFrame extends JFrame {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private RoundedTextField nameField, emailField, phoneField, addressField;
    private RoundedPasswordField passwordField, confirmField;
    private JLabel messageLabel;

    public RegisterFrame() {
        setTitle("FoodExpress - Create Account");
        setSize(560, 700);
        setMinimumSize(new Dimension(480, 640));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open full screen
        setMinimumSize(getSize());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new GridBagLayout());
        add(buildCard());
    }

    private RoundedPanel buildCard() {
        RoundedPanel card = new RoundedPanel(18);
        card.setPreferredSize(new Dimension(440, 620));
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(7, 0, 7, 0);

        JLabel title = new JLabel("Create your account");
        title.setFont(UITheme.h2());
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Sign up to start ordering delicious food");
        subtitle.setFont(UITheme.body());
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        nameField = new RoundedTextField("Full name", 20);
        emailField = new RoundedTextField("Email address", 20);
        phoneField = new RoundedTextField("Phone number", 20);
        addressField = new RoundedTextField("Delivery address", 20);
        passwordField = new RoundedPasswordField("Password (min 6 characters)", 20);
        confirmField = new RoundedPasswordField("Confirm password", 20);

        RoundedButton registerBtn = new RoundedButton("Create Account");
        registerBtn.addActionListener(e -> handleRegister());

        messageLabel = new JLabel(" ");
        messageLabel.setFont(UITheme.small());
        messageLabel.setForeground(UITheme.DANGER);

        JLabel loginLink = new JLabel("<html>Already have an account? <span style='color:#E23744;'><u>Login</u></span></html>");
        loginLink.setFont(UITheme.body());
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        int row = 0;
        gc.gridy = row++; card.add(title, gc);
        gc.gridy = row++; gc.insets = new Insets(0, 0, 16, 0); card.add(subtitle, gc);
        gc.insets = new Insets(7, 0, 7, 0);
        gc.gridy = row++; card.add(nameField, gc);
        gc.gridy = row++; card.add(emailField, gc);
        gc.gridy = row++; card.add(phoneField, gc);
        gc.gridy = row++; card.add(addressField, gc);
        gc.gridy = row++; card.add(passwordField, gc);
        gc.gridy = row++; card.add(confirmField, gc);
        gc.gridy = row++; gc.insets = new Insets(16, 0, 6, 0); card.add(registerBtn, gc);
        gc.gridy = row++; gc.insets = new Insets(0, 0, 12, 0); card.add(messageLabel, gc);
        gc.gridy = row++; card.add(loginLink, gc);

        return card;
    }

    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please fill in all fields.");
            return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            messageLabel.setText("Please enter a valid email address.");
            return;
        }
        if (password.length() < 6) {
            messageLabel.setText("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            messageLabel.setText("Passwords do not match.");
            return;
        }

        try {
            UserDAO dao = new UserDAO();
            if (dao.emailExists(email)) {
                messageLabel.setText("An account with this email already exists.");
                return;
            }
            dao.register(name, email, phone, address, password);
            JOptionPane.showMessageDialog(this,
                    "Account created successfully! Please login to continue.",
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            new LoginFrame().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            messageLabel.setText("Database error: " + ex.getMessage());
        }
    }
}
