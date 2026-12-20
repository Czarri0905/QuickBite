package com.quickbite.repository;

import com.quickbite.model.Order;

import java.util.ArrayList;
import java.util.List;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.Types;

import com.quickbite.model.enums.OrderStatus;
import com.quickbite.model.DiningTable;

public class OrderRepository {

    private static final String BASE_STRING = "SELECT o.order_no AS order_no, " +
            "o.user_id AS user_id, " +
            "o.order_type AS order_type, " +
            "o.STATUS AS order_status, " +
            "dt.table_no AS table_no, " +
            "o.created_at AS order_time, " +
            "dt.capacity " +
            "FROM orders o " +
            "LEFT JOIN dining_table dt ON o.table_no = dt.table_no ";

    private Order mapRow(ResultSet rs) throws SQLException {
        Order newOrder = new Order(rs.getInt("order_no"), rs.getString("order_type"));
        newOrder.setUserId(rs.getInt("user_id"));
        newOrder.setStatus(OrderStatus.valueOf(rs.getString("order_status")));

        Integer tableNo = rs.getObject("table_no", Integer.class);

        if (tableNo != null) {
            DiningTable table = new DiningTable(tableNo, rs.getInt("capacity"));
            newOrder.setTable(table);
        }
        return newOrder;
    }

    public List<Order> findAll() {
        String sql = BASE_STRING;

        List<Order> allOrders = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                allOrders.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return allOrders;
    }

    public Order findByOrderNo(int orderNo) {
        String sql = BASE_STRING + "WHERE o.order_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, orderNo);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Order> findByStatus(OrderStatus status) {
        String sql = BASE_STRING + "WHERE o.status = ? ORDER BY o.created_at ASC, o.order_no ASC";
        List<Order> ordersByStatus = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, status.name());
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ordersByStatus.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ordersByStatus;
    }

    public List<Order> findByTableNo(int tableNo) {
        String sql = BASE_STRING + "WHERE o.table_no = ? ORDER BY o.created_at ASC, o.order_no ASC";
        List<Order> ordersByTable = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, tableNo);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ordersByTable.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ordersByTable;
    }

    public List<Order> findByUserId(int userId) {
        String sql = BASE_STRING + "WHERE o.user_id = ? ORDER BY o.created_at DESC, o.order_no DESC";
        List<Order> ordersByUser = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ordersByUser.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ordersByUser;
    }

    public Order save(Order order) throws SQLException {
        String sql = "INSERT INTO orders (user_id, order_type, status, table_no) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, order.getUserId());
            pst.setString(2, order.getOrderType());
            pst.setString(3, order.getStatus().name());

            if (order.getTable() == null)
                pst.setNull(4, Types.INTEGER);
            else
                pst.setInt(4, order.getTable().getTableNo());

            if (pst.executeUpdate() != 1)
                throw new SQLException("Creating order failed, no rows affected.");

            try (ResultSet generateKeys = pst.getGeneratedKeys()) {
                if (generateKeys.next())
                    order.setOrderNo(generateKeys.getInt(1));
                else
                    throw new SQLException("Creating order failed, no ID obtained.");
            }
        }
        return order;
    }

    public boolean updateStatus(int orderNo, OrderStatus newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE order_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, newStatus.name());
            pst.setInt(2, orderNo);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
