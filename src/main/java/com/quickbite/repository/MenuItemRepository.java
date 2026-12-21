package com.quickbite.repository;

import java.util.ArrayList;
import java.util.List;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Statement;
import com.quickbite.model.MenuItem;

public class MenuItemRepository {

    private static volatile Boolean hasImagePathColumn;

    private static boolean supportsImagePath(Connection conn) throws SQLException {
        Boolean cached = hasImagePathColumn;
        if (cached != null) {
            return cached;
        }
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getColumns(conn.getCatalog(), null, "menu_item", "image_path")) {
            boolean exists = rs.next();
            hasImagePathColumn = exists;
            return exists;
        }
    }

    private static String baseSelect(boolean includeImagePath) {
        return "SELECT m.item_id AS item_id, " +
                "m.NAME AS item_name, " +
                "c.NAME AS category_name, " +
                "m.price, " +
                "m.available" +
                (includeImagePath ? ", m.image_path " : " ") +
                "FROM menu_item m " +
                "JOIN category c ON m.category_id = c.category_id ";
    }

    private MenuItem mapRow(ResultSet rs, boolean includeImagePath) throws SQLException {
        MenuItem item = new MenuItem();
        item.setItemId(rs.getInt("item_id"));
        item.setName(rs.getString("item_name"));
        item.setCategory(rs.getString("category_name"));
        item.setPrice(rs.getDouble("price"));
        item.setAvailability(rs.getInt("available") == 1);
        if (includeImagePath) {
            item.setImagePath(rs.getString("image_path"));
        }
        return item;
    }

    public List<MenuItem> findAll() {

        List<MenuItem> allItems = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean includeImagePath = supportsImagePath(conn);
            try (PreparedStatement pst = conn.prepareStatement(baseSelect(includeImagePath));
                    ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    allItems.add(mapRow(rs, includeImagePath));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return allItems;
    }

    public List<MenuItem> findAvailableItems() {
        List<MenuItem> availableItems = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean includeImagePath = supportsImagePath(conn);
            String query = baseSelect(includeImagePath) + "WHERE m.available = 1;";
            try (PreparedStatement pst = conn.prepareStatement(query);
                    ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    availableItems.add(mapRow(rs, includeImagePath));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return availableItems;
    }

    /** Returns top-selling available menu items ordered by total quantity sold in order_item. */
    public List<MenuItem> findBestSellers(int limit) {
        List<MenuItem> bestSellers = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean includeImagePath = supportsImagePath(conn);
            String query = "SELECT m.item_id AS item_id, " +
                    "m.NAME AS item_name, " +
                    "c.NAME AS category_name, " +
                    "m.price, " +
                    "m.available" +
                    (includeImagePath ? ", m.image_path" : "") + ", " +
                    "SUM(oi.quantity) AS total_sold " +
                    "FROM order_item oi " +
                    "JOIN menu_item m ON oi.item_id = m.item_id " +
                    "JOIN category c ON m.category_id = c.category_id " +
                    "WHERE m.available = 1 " +
                    "GROUP BY m.item_id, m.NAME, c.NAME, m.price, m.available" +
                    (includeImagePath ? ", m.image_path " : " ") +
                    "ORDER BY total_sold DESC, m.item_id ASC " +
                    "LIMIT ?";
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setInt(1, Math.max(1, limit));
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        bestSellers.add(mapRow(rs, includeImagePath));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bestSellers;
    }

    public MenuItem findById(int itemId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean includeImagePath = supportsImagePath(conn);
            String query = baseSelect(includeImagePath) + "WHERE m.item_id = ? AND m.available = 1;";
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setInt(1, itemId);

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs, includeImagePath);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<MenuItem> findByCategory(String category) {
        List<MenuItem> itemsByCategory = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean includeImagePath = supportsImagePath(conn);
            String query = baseSelect(includeImagePath) + "WHERE c.NAME = ? AND m.available = 1;";
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setString(1, category);

                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        itemsByCategory.add(mapRow(rs, includeImagePath));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return itemsByCategory;
    }

    public MenuItem save(MenuItem item, int categoryID) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean includeImagePath = supportsImagePath(conn);
            String sql = includeImagePath
                    ? "INSERT INTO menu_item (NAME, category_id, price, available, image_path) VALUES (?, ?, ?, ?, ?)"
                    : "INSERT INTO menu_item (NAME, category_id, price, available) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, item.getName());
                pst.setInt(2, categoryID);
                pst.setDouble(3, item.getPrice());
                pst.setInt(4, item.isAvailable() ? 1 : 0);
                if (includeImagePath) {
                    pst.setString(5, item.getImagePath());
                }

                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    try (ResultSet rs = pst.getGeneratedKeys()) {
                        if (rs.next()) {
                            item.setItemId(rs.getInt(1));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return item;
    }

    public boolean update(MenuItem item, int categoryID) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean includeImagePath = supportsImagePath(conn);
            String sql = includeImagePath
                    ? "UPDATE menu_item SET NAME = ?, category_id = ?, price = ?, available = ?, image_path = ? WHERE item_id = ?;"
                    : "UPDATE menu_item SET NAME = ?, category_id = ?, price = ?, available = ? WHERE item_id = ?;";
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, item.getName());
                pst.setInt(2, categoryID);
                pst.setDouble(3, item.getPrice());
                pst.setInt(4, item.isAvailable() ? 1 : 0);
                if (includeImagePath) {
                    pst.setString(5, item.getImagePath());
                    pst.setInt(6, item.getItemId());
                } else {
                    pst.setInt(5, item.getItemId());
                }

                int rowsAffected = pst.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateAvailability(int itemId, boolean available) {
        String sql = "UPDATE menu_item SET available = ? WHERE item_id = ?;";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, available ? 1 : 0);
            pst.setInt(2, itemId);

            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePrice(int itemId, double price) {
        String sql = "UPDATE menu_item SET price = ? WHERE item_id = ?;";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDouble(1, price);
            pst.setInt(2, itemId);

            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Soft delete method to mark an item as unavailable instead of deleting it from the database
    public boolean softDelete(int itemId) {
        return updateAvailability(itemId, false);
    }

    // Hard delete method to remove an item from the database
    public boolean delete(int itemId) {
        String sql = "DELETE FROM menu_item WHERE item_id = ?;";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, itemId);
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}