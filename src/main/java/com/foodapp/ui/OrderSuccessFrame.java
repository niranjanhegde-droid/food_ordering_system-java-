package com.foodapp.ui;

import com.foodapp.model.Order;
import com.foodapp.util.EmojiText;
import com.foodapp.util.ReceiptGenerator;
import com.foodapp.util.RoundedButton;
import com.foodapp.util.RoundedPanel;
import com.foodapp.util.SessionManager;
import com.foodapp.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class OrderSuccessFrame extends JFrame {

    private final Order order;

    public OrderSuccessFrame(Order order) {
        this.order = order;
        setTitle("FoodExpress - Order Confirmed");
        setSize(620, 720);
        setMinimumSize(new Dimension(520, 600));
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

        add(buildBanner(), BorderLayout.NORTH);
        add(buildReceiptArea(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildBanner() {
        JPanel banner = new JPanel();
        banner.setBackground(UITheme.SUCCESS);
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));

        Font iconFont = new Font(UITheme.FONT_FAMILY, Font.PLAIN, 40);
        JLabel icon = new JLabel(EmojiText.html("✅", iconFont));
        icon.setFont(iconFont);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Order Placed Successfully!");
        title.setFont(UITheme.h2());
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Order #" + order.getOrderId() + "  •  " + order.getRestaurantName());
        subtitle.setFont(UITheme.body());
        subtitle.setForeground(new Color(255, 255, 255, 230));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        banner.add(icon);
        banner.add(title);
        banner.add(Box.createVerticalStrut(4));
        banner.add(subtitle);
        return banner;
    }

    private JScrollPane buildReceiptArea() {
        JTextArea receiptArea = new JTextArea(ReceiptGenerator.generate(order, SessionManager.getCurrentUser().getFullName()));
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));
        return scroll;
    }

    private JPanel buildFooter() {
        RoundedPanel footer = new RoundedPanel(0);
        footer.setCardBackground(Color.WHITE);
        footer.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        RoundedButton saveBtn = new RoundedButton(EmojiText.html("💾 Save Receipt", UITheme.bold()), UITheme.ACCENT, UITheme.ACCENT.darker(), Color.WHITE);
        saveBtn.addActionListener(e -> saveReceipt());

        RoundedButton trackBtn = new RoundedButton(EmojiText.html("📦 Track My Orders", UITheme.bold()));
        trackBtn.addActionListener(e -> { new MyOrdersFrame().setVisible(true); dispose(); });

        RoundedButton homeBtn = new RoundedButton(EmojiText.html("🏠 Back to Home", UITheme.bold()), UITheme.TEXT_PRIMARY, UITheme.TEXT_PRIMARY.darker(), Color.WHITE);
        homeBtn.addActionListener(e -> { new DashboardFrame().setVisible(true); dispose(); });

        footer.add(saveBtn);
        footer.add(trackBtn);
        footer.add(homeBtn);
        return footer;
    }

    private void saveReceipt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Receipt_Order" + order.getOrderId() + ".txt"));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                ReceiptGenerator.saveToFile(
                        ReceiptGenerator.generate(order, SessionManager.getCurrentUser().getFullName()),
                        chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Receipt saved successfully!",
                        "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save file:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
