package com.foodapp.dao;

import com.foodapp.config.DBConnection;
import com.foodapp.model.Restaurant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RestaurantDAO {

    public List<Restaurant> getAllActive() throws SQLException {
        List<Restaurant> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurants WHERE is_active = TRUE ORDER BY rating DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Restaurant> search(String keyword) throws SQLException {
        List<Restaurant> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurants WHERE is_active = TRUE AND " +
                "(name LIKE ? OR cuisine_type LIKE ?) ORDER BY rating DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Restaurant> getAllForAdmin() throws SQLException {
        List<Restaurant> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurants ORDER BY restaurant_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Restaurant findById(int id) throws SQLException {
        String sql = "SELECT * FROM restaurants WHERE restaurant_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int add(Restaurant r) throws SQLException {
        String sql = "INSERT INTO restaurants (name, cuisine_type, address, rating, delivery_time_min, image_emoji, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getName());
            ps.setString(2, r.getCuisineType());
            ps.setString(3, r.getAddress());
            ps.setDouble(4, r.getRating());
            ps.setInt(5, r.getDeliveryTimeMin());
            ps.setString(6, r.getImageEmoji());
            ps.setBoolean(7, r.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public void update(Restaurant r) throws SQLException {
        String sql = "UPDATE restaurants SET name=?, cuisine_type=?, address=?, rating=?, delivery_time_min=?, image_emoji=?, is_active=? " +
                "WHERE restaurant_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getName());
            ps.setString(2, r.getCuisineType());
            ps.setString(3, r.getAddress());
            ps.setDouble(4, r.getRating());
            ps.setInt(5, r.getDeliveryTimeMin());
            ps.setString(6, r.getImageEmoji());
            ps.setBoolean(7, r.isActive());
            ps.setInt(8, r.getRestaurantId());
            ps.executeUpdate();
        }
    }

    public void delete(int restaurantId) throws SQLException {
        String sql = "DELETE FROM restaurants WHERE restaurant_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            ps.executeUpdate();
        }
    }

    private Restaurant mapRow(ResultSet rs) throws SQLException {
        return new Restaurant(
                rs.getInt("restaurant_id"),
                rs.getString("name"),
                rs.getString("cuisine_type"),
                rs.getString("address"),
                rs.getDouble("rating"),
                rs.getInt("delivery_time_min"),
                rs.getString("image_emoji"),
                rs.getBoolean("is_active")
        );
    }
}
