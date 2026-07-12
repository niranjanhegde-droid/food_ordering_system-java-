package com.foodapp.dao;

import com.foodapp.config.DBConnection;
import com.foodapp.model.CartItem;
import com.foodapp.model.Order;
import com.foodapp.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    /**
     * Places a new order + its line items inside a single DB transaction,
     * so a failure never leaves an order without items (or vice versa).
     */
    public int placeOrder(Order order, List<CartItem> cartItems) throws SQLException {
        String orderSql = "INSERT INTO orders (user_id, restaurant_id, delivery_address, subtotal, tax, " +
                "delivery_fee, total_amount, payment_method, transaction_id, payment_status, order_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, item_id, item_name, quantity, price) VALUES (?, ?, ?, ?, ?)";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int orderId;
            try (PreparedStatement ps = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, order.getUserId());
                ps.setInt(2, order.getRestaurantId());
                ps.setString(3, order.getDeliveryAddress());
                ps.setDouble(4, order.getSubtotal());
                ps.setDouble(5, order.getTax());
                ps.setDouble(6, order.getDeliveryFee());
                ps.setDouble(7, order.getTotalAmount());
                ps.setString(8, order.getPaymentMethod());
                ps.setString(9, order.getTransactionId());
                ps.setString(10, order.getPaymentStatus());
                ps.setString(11, order.getOrderStatus());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Failed to obtain order id");
                    orderId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                for (CartItem ci : cartItems) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, ci.getMenuItem().getItemId());
                    ps.setString(3, ci.getMenuItem().getName());
                    ps.setInt(4, ci.getQuantity());
                    ps.setDouble(5, ci.getMenuItem().getPrice());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            con.commit();
            return orderId;
        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) con.setAutoCommit(true);
        }
    }

    public List<Order> getOrdersByUser(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, r.name AS restaurant_name FROM orders o " +
                "JOIN restaurants r ON o.restaurant_id = r.restaurant_id " +
                "WHERE o.user_id = ? ORDER BY o.order_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) orders.add(mapOrderRow(rs));
            }
        }
        for (Order o : orders) o.setItems(getOrderItems(o.getOrderId()));
        return orders;
    }

    public List<Order> getAllOrdersForAdmin() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, r.name AS restaurant_name FROM orders o " +
                "JOIN restaurants r ON o.restaurant_id = r.restaurant_id " +
                "ORDER BY o.order_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) orders.add(mapOrderRow(rs));
        }
        for (Order o : orders) o.setItems(getOrderItems(o.getOrderId()));
        return orders;
    }

    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT o.*, r.name AS restaurant_name FROM orders o " +
                "JOIN restaurants r ON o.restaurant_id = r.restaurant_id WHERE o.order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order o = mapOrderRow(rs);
                    o.setItems(getOrderItems(orderId));
                    return o;
                }
            }
        }
        return null;
    }

    public void updateOrderStatus(int orderId, String newStatus) throws SQLException {
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    private List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem oi = new OrderItem();
                    oi.setOrderItemId(rs.getInt("order_item_id"));
                    oi.setOrderId(rs.getInt("order_id"));
                    oi.setItemId(rs.getInt("item_id"));
                    oi.setItemName(rs.getString("item_name"));
                    oi.setQuantity(rs.getInt("quantity"));
                    oi.setPrice(rs.getDouble("price"));
                    items.add(oi);
                }
            }
        }
        return items;
    }

    private Order mapOrderRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setUserId(rs.getInt("user_id"));
        o.setRestaurantId(rs.getInt("restaurant_id"));
        o.setRestaurantName(rs.getString("restaurant_name"));
        o.setOrderDate(rs.getTimestamp("order_date"));
        o.setDeliveryAddress(rs.getString("delivery_address"));
        o.setSubtotal(rs.getDouble("subtotal"));
        o.setTax(rs.getDouble("tax"));
        o.setDeliveryFee(rs.getDouble("delivery_fee"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setTransactionId(rs.getString("transaction_id"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setOrderStatus(rs.getString("order_status"));
        return o;
    }
}
