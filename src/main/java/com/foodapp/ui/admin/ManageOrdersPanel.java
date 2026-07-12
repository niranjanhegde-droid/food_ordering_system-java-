package com.foodapp.ui.admin;

import com.foodapp.dao.OrderDAO;
import com.foodapp.model.Order;
import com.foodapp.util.RoundedButton;
import com.foodapp.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

public class ManageOrdersPanel extends JPanel {

    private final OrderDAO orderDao = new OrderDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private static final String[] STATUSES = {"PLACED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"};

    public ManageOrdersPanel() {
        setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("All Orders");
        title.setFont(UITheme.h2());

        RoundedButton refreshBtn = new RoundedButton("Refresh");
        refreshBtn.addActionListener(e -> loadData());

        topBar.add(title, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        String[] cols = {"Order ID", "Customer ID", "Restaurant", "Date", "Total", "Payment", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(UITheme.body());
        table.getTableHeader().setFont(UITheme.bold());

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bottomRow.setOpaque(false);
        bottomRow.add(new JLabel("Update status of selected order:"));
        JComboBox<String> statusCombo = new JComboBox<>(STATUSES);
        bottomRow.add(statusCombo);
        RoundedButton updateBtn = new RoundedButton("Update Status", UITheme.ACCENT, UITheme.ACCENT.darker(), Color.WHITE);
        updateBtn.addActionListener(e -> updateStatus((String) statusCombo.getSelectedItem()));
        bottomRow.add(updateBtn);

        add(topBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomRow, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Order> orders = orderDao.getAllOrdersForAdmin();
            SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
            for (Order o : orders) {
                tableModel.addRow(new Object[]{
                        o.getOrderId(), o.getUserId(), o.getRestaurantName(),
                        o.getOrderDate() != null ? fmt.format(o.getOrderDate()) : "",
                        String.format("₹%.2f", o.getTotalAmount()),
                        o.getPaymentMethod() + " (" + o.getPaymentStatus() + ")",
                        o.getOrderStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load orders:\n" + ex.getMessage());
        }
    }

    private void updateStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order first.");
            return;
        }
        int orderId = (int) tableModel.getValueAt(row, 0);
        try {
            orderDao.updateOrderStatus(orderId, newStatus);
            loadData();
            JOptionPane.showMessageDialog(this, "Order #" + orderId + " status updated to " + newStatus + ".");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not update status: " + ex.getMessage());
        }
    }
}
