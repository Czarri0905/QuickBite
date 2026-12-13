package com.quickbite.repository;

import com.quickbite.model.MenuItem;
import com.quickbite.model.OrderItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderItemRepository {

    private static final String BASE_STRING = "SELECT oi.order_item_id," +
            "oi.order_no, " +
            "oi.item_id, " +
            "mi.NAME AS item_name, " +
            "oi.quantity, " +
            "oi.size, " +
            "oi.remarks, " +
            "oi.unit_price, " +
            "a.addon_id, " +
            "a.NAME AS addon_name, " +
            "oia.extra_price " +
            "FROM order_item oi " +
            "INNER JOIN menu_item mi ON oi.item_id = mi.item_id " +
            "LEFT JOIN order_item_addon oia ON oi.order_item_id = oia.order_item_id " +
            "LEFT JOIN add_on a ON oia.addon_id = a.addon_id ";

    private OrderItem mapRowToOrderItem(ResultSet rs) throws SQLException {
        MenuItem menuItem = new MenuItem();
        menuItem.setItemId(rs.getInt("item_id"));
        menuItem.setName(rs.getString("item_name"));

        OrderItem orderItem = new OrderItem(
                menuItem,
                rs.getInt("quantity"),
                rs.getString("size"),
                rs.getString("remarks"));
                orderItem.setOrderItemId(rs.getInt("order_item_id"));
                orderItem.setUnitPrice(rs.getDouble("unit_price"));
        return orderItem;
    }

    public int save(int orderNo, OrderItem orderItem) throws SQLException {
        String sql = "INSERT INTO order_item(order_no, item_id, quantity, size, remarks, unit_price) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            MenuItem item = orderItem.getItem();

            pst.setInt(1, orderNo);
            pst.setInt(2, item.getItemId());
            pst.setInt(3, orderItem.getQuantity());
            pst.setString(4, orderItem.getSize());
            pst.setString(5, orderItem.getRemarks());
            pst.setDouble(6, orderItem.getSubtotal());

            if (pst.executeUpdate() > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next())
                        return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to save order item for order number: " + orderNo);
    }

    public void addAddons(int orderItemId, int addOnId, double extraPrice) throws SQLException {
        String sql = "INSERT INTO order_item_addon(order_item_id, addon_id, extra_price) VALUES(?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, orderItemId);
            pst.setInt(2, addOnId);
            pst.setDouble(3, extraPrice);

            if (pst.executeUpdate() == 0) {
                throw new SQLException("Failed to add addon for order item ID: " + orderItemId);
            }
        }
    }

    public OrderItem findById(int orderItemId) throws SQLException {
        String sql = BASE_STRING + "WHERE oi.order_item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, orderItemId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRowToOrderItem(rs);
                }
            }
        }
        throw new SQLException("Order item not found for ID: " + orderItemId);
    }

    public List<OrderItem> findOrderLines(int orderNo) {
        
    }
}
