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
            "LEFT JOIN add_on a ON oia.addon_id = a.addon_id " +
            "WHERE oi.order_no = ? ";

            private OrderItem mapRowToOrderItem(ResultSet rs) throws SQLException {
                return null; // Placeholder for actual implementation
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
}
