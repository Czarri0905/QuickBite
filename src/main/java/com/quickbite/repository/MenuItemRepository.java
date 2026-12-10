package com.quickbite.repository;

import java.util.ArrayList;
import java.util.List;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.Statement;
import com.quickbite.model.MenuItem;

public class MenuItemRepository {

    private static final String BASE_SELECT = "SELECT m.item_id AS item_id, " +
            "m.NAME AS item_name, " +
            "c.NAME AS category_name, " +
            "m.price, " +
            "m.available " +
            "FROM menu_item m " +
            "JOIN category c ON m.category_id = c.category_id";

    private MenuItem mapRow(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setItemId(rs.getInt("item_id"));
        item.setName(rs.getString("item_name"));
        item.setCategory(rs.getString("category_name"));
        item.setPrice(rs.getDouble("price"));
        item.setAvailability(rs.getInt("available") == 1);
        return item;
    }

    public List<MenuItem> findAll() {

        List<MenuItem> allItems = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(BASE_SELECT);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                allItems.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return allItems;
    }

    public List<MenuItem> findAvailableItems() {
        String query = BASE_SELECT + "WHERE m.available = 1;";

        List<MenuItem> availableItems = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(query);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                availableItems.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return availableItems;
    }

    public MenuItem findById(int itemId) {

        String query = BASE_SELECT + "WHERE m.item_id = ?;";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, itemId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<MenuItem> findByCategory(String category) {
        String query = BASE_SELECT + "WHERE c.NAME = ?;";

        List<MenuItem> itemsByCategory = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, category);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    itemsByCategory.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return itemsByCategory;
    }

    public MenuItem save(MenuItem item, int categoryID) {
        String sql = "INSERT INTO menu_item (NAME, category_id, price, available) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, item.getName());
            pst.setInt(2, categoryID);
            pst.setDouble(3, item.getPrice());
            pst.setInt(4, item.isAvailable() ? 1 : 0);

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        item.setItemId(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return item;
    }
}