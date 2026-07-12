package com.foodapp.ui.admin;

import com.foodapp.dao.MenuItemDAO;
import com.foodapp.dao.RestaurantDAO;
import com.foodapp.model.MenuItem;
import com.foodapp.model.Restaurant;
import com.foodapp.util.RoundedButton;
import com.foodapp.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ManageMenuPanel extends JPanel {

    private final MenuItemDAO menuDao = new MenuItemDAO();
    private final RestaurantDAO restaurantDao = new RestaurantDAO();
    private JComboBox<Restaurant> restaurantCombo;
    private DefaultTableModel tableModel;
    private JTable table;

    public ManageMenuPanel() {
        setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Manage Menu Items");
        title.setFont(UITheme.h2());

        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        selectorRow.setOpaque(false);
        selectorRow.add(new JLabel("Restaurant:"));
        restaurantCombo = new JComboBox<>();
        restaurantCombo.addActionListener(e -> loadData());
        selectorRow.add(restaurantCombo);

        RoundedButton addBtn = new RoundedButton("+ Add Item");
        addBtn.addActionListener(e -> openEditor(null));

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(title, BorderLayout.NORTH);
        JPanel selectorAndAdd = new JPanel(new BorderLayout());
        selectorAndAdd.setOpaque(false);
        selectorAndAdd.add(selectorRow, BorderLayout.WEST);
        selectorAndAdd.add(addBtn, BorderLayout.EAST);
        north.add(selectorAndAdd, BorderLayout.SOUTH);
        north.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        String[] cols = {"ID", "Name", "Category", "Price", "Veg?", "Available?"};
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
        buttonRow.add(editBtn);
        buttonRow.add(deleteBtn);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonRow, BorderLayout.SOUTH);

        loadRestaurants();
    }

    private void loadRestaurants() {
        try {
            List<Restaurant> list = restaurantDao.getAllForAdmin();
            restaurantCombo.removeAllItems();
            for (Restaurant r : list) restaurantCombo.addItem(r);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load restaurants:\n" + ex.getMessage());
        }
    }

    private Restaurant selectedRestaurant() {
        return (Restaurant) restaurantCombo.getSelectedItem();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        Restaurant r = selectedRestaurant();
        if (r == null) return;
        try {
            List<MenuItem> items = menuDao.getAllByRestaurantForAdmin(r.getRestaurantId());
            for (MenuItem m : items) {
                tableModel.addRow(new Object[]{
                        m.getItemId(), m.getName(), m.getCategory(),
                        String.format("%.2f", m.getPrice()),
                        m.isVeg() ? "Veg" : "Non-Veg",
                        m.isAvailable() ? "Yes" : "No"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load menu items:\n" + ex.getMessage());
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item to edit.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            MenuItem item = menuDao.findById(id);
            openEditor(item);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this menu item?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                menuDao.delete(id);
                loadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not delete: " + ex.getMessage());
            }
        }
    }

    private void openEditor(MenuItem existing) {
        Restaurant r = selectedRestaurant();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Please select a restaurant first.");
            return;
        }
        JTextField nameField = new JTextField(existing != null ? existing.getName() : "", 20);
        JTextField descField = new JTextField(existing != null ? existing.getDescription() : "", 20);
        JTextField priceField = new JTextField(existing != null ? String.valueOf(existing.getPrice()) : "", 8);
        JTextField categoryField = new JTextField(existing != null ? existing.getCategory() : "Main Course", 15);
        JCheckBox vegBox = new JCheckBox("Vegetarian", existing == null || existing.isVeg());
        JCheckBox availableBox = new JCheckBox("Available", existing == null || existing.isAvailable());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Description:")); panel.add(descField);
        panel.add(new JLabel("Price (₹):")); panel.add(priceField);
        panel.add(new JLabel("Category:")); panel.add(categoryField);
        panel.add(new JLabel("")); panel.add(vegBox);
        panel.add(new JLabel("")); panel.add(availableBox);

        int result = JOptionPane.showConfirmDialog(this, panel,
                existing != null ? "Edit Menu Item" : "Add Menu Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                MenuItem m = existing != null ? existing : new MenuItem();
                m.setRestaurantId(r.getRestaurantId());
                m.setName(nameField.getText().trim());
                m.setDescription(descField.getText().trim());
                m.setPrice(Double.parseDouble(priceField.getText().trim()));
                m.setCategory(categoryField.getText().trim());
                m.setVeg(vegBox.isSelected());
                m.setAvailable(availableBox.isSelected());

                if (m.getName().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Name is required.");
                    return;
                }

                if (existing != null) {
                    menuDao.update(m);
                } else {
                    menuDao.add(m);
                }
                loadData();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Price must be a valid number.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage());
            }
        }
    }
}
