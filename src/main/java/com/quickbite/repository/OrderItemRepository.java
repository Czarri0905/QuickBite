package com.quickbite.repository;

import com.quickbite.model.AddOn;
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

    private static final String BASE_STRING = "SELECT oi.order_item_id, " +
            "oi.order_no, " +
            "oi.item_id, " +
            "mi.NAME AS item_name, " +
            "oi.quantity, " +
            "oi.size, " +
            "oi.remarks, " +
            "oi.unit_price " +
            "FROM order_item oi " +
            "INNER JOIN menu_item mi ON oi.item_id = mi.item_id ";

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
        orderItem.setUnitPrice(rs.getBigDecimal("unit_price"));
        return orderItem;
    }

    public int save(int orderNo, OrderItem orderItem) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return save(orderNo, orderItem, conn);
        }
    }

    /** Saves an order item using an existing JDBC connection for transaction support. */
    public int save(int orderNo, OrderItem orderItem, Connection conn) throws SQLException {
        String sql = "INSERT INTO order_item(order_no, item_id, quantity, size, remarks, unit_price) VALUES(?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            MenuItem item = orderItem.getItem();

            pst.setInt(1, orderNo);
            pst.setInt(2, item.getItemId());
            pst.setInt(3, orderItem.getQuantity());
            pst.setString(4, orderItem.getSize());
            pst.setString(5, orderItem.getRemarks());
            pst.setBigDecimal(6, orderItem.getUnitPrice());

            if (pst.executeUpdate() > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        orderItem.setOrderItemId(id);
                        return id;
                    }
                }
            }
        }
        throw new SQLException("Failed to save order item for order number: " + orderNo);
    }

    public void addAddons(int orderItemId, AddOn addOn) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            addAddons(orderItemId, addOn, conn);
        }
    }

    /** Saves an order item add-on using an existing JDBC connection for transaction support. */
    public void addAddons(int orderItemId, AddOn addOn, Connection conn) throws SQLException {
        String sql = "INSERT INTO order_item_addon(order_item_id, addon_id, extra_price) " +
                "SELECT ?, addon_id, ? FROM add_on WHERE NAME = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, orderItemId);
            pst.setDouble(2, addOn.getPrice());
            pst.setString(3, addOn.getName());

            if (pst.executeUpdate() == 0) {
                throw new SQLException("Failed to add addon '" + addOn.getName()
                        + "' for order item ID: " + orderItemId);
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

    public List<OrderItem> findByOrderNo(int orderNo) throws SQLException {
        String sql = BASE_STRING + "WHERE oi.order_no = ?";

        List<OrderItem> orderItems = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, orderNo);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    orderItems.add(mapRowToOrderItem(rs));
                }
            }
        }
        return orderItems;
    }

    public void saveAll(int orderNo, List<OrderItem> items) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            saveAll(orderNo, items, conn);
        }
    }

    /** Saves all order items and their add-ons within an existing JDBC transaction. */
    public void saveAll(int orderNo, List<OrderItem> items, Connection conn) throws SQLException {
        for (OrderItem orderItem : items) {
            int orderItemId = this.save(orderNo, orderItem, conn);
            if (orderItem.hasAddOn()) {
                for (AddOn addOn : orderItem.getAddOns()) {
                    this.addAddons(orderItemId, addOn, conn);
                }
            }
        }
    }
}
