package com.foodapp.ui.admin;

import com.foodapp.dao.RestaurantDAO;
import com.foodapp.model.Restaurant;
import com.foodapp.util.EmojiText;
import com.foodapp.util.RoundedButton;
import com.foodapp.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ManageRestaurantsPanel extends JPanel {

    private final RestaurantDAO dao = new RestaurantDAO();
    private DefaultTableModel tableModel;
    private JTable table;

    public ManageRestaurantsPanel() {
        setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Manage Restaurants (Hotels)");
        title.setFont(UITheme.h2());

        RoundedButton addBtn = new RoundedButton("+ Add Restaurant");
        addBtn.addActionListener(e -> openEditor(null));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        String[] cols = {"ID", "Name", "Cuisine", "Address", "Rating", "Delivery(min)", "Active"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(UITheme.body());
        table.getTableHeader().setFont(UITheme.bold());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonRow.setOpaque(false);
        RoundedButton editBtn = new RoundedButton("Edit Selected", UITheme.ACCENT, UITheme.ACCENT.darker(), Color.WHITE);
        editBtn.addActionListener(e -> editSelected());
        RoundedButton deleteBtn = new RoundedButton("Delete Selected", UITheme.DANGER, UITheme.DANGER.darker(), Color.WHITE);
        deleteBtn.addActionListener(e -> deleteSelected());
        RoundedButton refreshBtn = new RoundedButton("Refresh", UITheme.TEXT_PRIMARY, UITheme.TEXT_PRIMARY.darker(), Color.WHITE);
        refreshBtn.addActionListener(e -> loadData());
        buttonRow.add(editBtn);
        buttonRow.add(deleteBtn);
        buttonRow.add(refreshBtn);

        add(topBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonRow, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Restaurant> list = dao.getAllForAdmin();
            for (Restaurant r : list) {
                tableModel.addRow(new Object[]{
                        r.getRestaurantId(), r.getName(), r.getCuisineType(), r.getAddress(),
                        r.getRating(), r.getDeliveryTimeMin(), r.isActive() ? "Yes" : "No"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load restaurants:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a restaurant to edit.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            Restaurant r = dao.findById(id);
            openEditor(r);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a restaurant to delete.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + name + "\" and all its menu items? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.delete(id);
                loadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not delete: " + ex.getMessage());
            }
        }
    }

    private void openEditor(Restaurant existing) {
        JTextField nameField = new JTextField(existing != null ? existing.getName() : "", 20);
        JTextField cuisineField = new JTextField(existing != null ? existing.getCuisineType() : "", 20);
        JTextField addressField = new JTextField(existing != null ? existing.getAddress() : "", 20);
        JTextField ratingField = new JTextField(existing != null ? String.valueOf(existing.getRating()) : "4.0", 6);
        JTextField deliveryField = new JTextField(existing != null ? String.valueOf(existing.getDeliveryTimeMin()) : "30", 6);
        JTextField emojiField = new JTextField(existing != null ? existing.getImageEmoji() : "🍽️", 4);
        emojiField.setFont(new Font(EmojiText.EMOJI_FONT_FAMILY, Font.PLAIN, 18));
        JCheckBox activeBox = new JCheckBox("Active", existing == null || existing.isActive());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Cuisine Type:")); panel.add(cuisineField);
        panel.add(new JLabel("Address:")); panel.add(addressField);
        panel.add(new JLabel("Rating (0-5):")); panel.add(ratingField);
        panel.add(new JLabel("Delivery Time (min):")); panel.add(deliveryField);
        panel.add(new JLabel("Icon (emoji):")); panel.add(emojiField);
        panel.add(new JLabel("")); panel.add(activeBox);

        int result = JOptionPane.showConfirmDialog(this, panel,
                existing != null ? "Edit Restaurant" : "Add Restaurant",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Restaurant r = existing != null ? existing : new Restaurant();
                r.setName(nameField.getText().trim());
                r.setCuisineType(cuisineField.getText().trim());
                r.setAddress(addressField.getText().trim());
                r.setRating(Double.parseDouble(ratingField.getText().trim()));
                r.setDeliveryTimeMin(Integer.parseInt(deliveryField.getText().trim()));
                r.setImageEmoji(emojiField.getText().trim());
                r.setActive(activeBox.isSelected());

                if (r.getName().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Name is required.");
                    return;
                }

                if (existing != null) {
                    dao.update(r);
                } else {
                    dao.add(r);
                }
                loadData();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Rating and Delivery Time must be numbers.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage());
            }
        }
    }
}
