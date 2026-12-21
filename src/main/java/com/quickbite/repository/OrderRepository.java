package com.quickbite.repository;

import com.quickbite.model.Order;

import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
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

    public List<Order> findAll() throws SQLException {
        String sql = BASE_STRING;
        List<Order> allOrders = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                allOrders.add(mapRow(rs));
            }
        }
        return allOrders;
    }

    public Order findByOrderNo(int orderNo) throws SQLException {
        String sql = BASE_STRING + "WHERE o.order_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, orderNo);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Order> findByStatus(OrderStatus status) throws SQLException {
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
        }
        return ordersByStatus;
    }

    public List<Order> findByTableNo(int tableNo) throws SQLException {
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
        }
        return ordersByTable;
    }

    public List<Order> findByUserId(int userId) throws SQLException {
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
        }
        return ordersByUser;
    }

    public Order save(Order order) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return save(order, conn);
        }
    }

    /** Saves an order using an existing JDBC connection so callers can wrap it in a transaction. */
    public Order save(Order order, Connection conn) throws SQLException {
        String sql = "INSERT INTO orders (user_id, order_type, status, table_no) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, order.getUserId());
            pst.setString(2, order.getOrderType());
            pst.setString(3, order.getStatus().name());

            if (order.getTable() == null) {
                pst.setNull(4, Types.INTEGER);
            } else {
                pst.setInt(4, order.getTable().getTableNo());
            }

            if (pst.executeUpdate() != 1) {
                throw new SQLException("Creating order failed, no rows affected.");
            }

            try (ResultSet generateKeys = pst.getGeneratedKeys()) {
                if (generateKeys.next()) {
                    order.setOrderNo(generateKeys.getInt(1));
                } else {
                    throw new SQLException("Creating order failed, no ID obtained.");
                }
            }
        }
        return order;
    }

    public record UserOrderSummary(
            int orderNo,
            String orderType,
            OrderStatus status,
            Integer tableNo,
            String transactionNo,
            Timestamp dateTime,
            double total,
            String paymentType,
            int itemCount) {
    }

    public List<UserOrderSummary> findUserOrderSummaries(int userId) throws SQLException {
        String sql = "SELECT o.order_no, o.order_type, o.status AS order_status, o.table_no, " +
                "tr.transaction_no, tr.date_time, COALESCE(tr.total, p.amount, 0) AS total, " +
                "COALESCE(p.payment_type, 'CASH') AS payment_type, " +
                "COALESCE(SUM(oi.quantity), 0) AS item_count " +
                "FROM orders o " +
                "LEFT JOIN transaction_record tr ON tr.order_no = o.order_no " +
                "LEFT JOIN payment p ON p.order_no = o.order_no " +
                "LEFT JOIN order_item oi ON oi.order_no = o.order_no " +
                "WHERE o.user_id = ? " +
                "GROUP BY o.order_no, o.order_type, o.status, o.table_no, " +
                "tr.transaction_no, tr.date_time, tr.total, p.amount, p.payment_type " +
                "ORDER BY o.created_at DESC, o.order_no DESC";
        List<UserOrderSummary> summaries = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    summaries.add(new UserOrderSummary(
                            rs.getInt("order_no"),
                            rs.getString("order_type"),
                            OrderStatus.valueOf(rs.getString("order_status")),
                            rs.getObject("table_no", Integer.class),
                            rs.getString("transaction_no"),
                            rs.getTimestamp("date_time"),
                            rs.getDouble("total"),
                            rs.getString("payment_type"),
                            rs.getInt("item_count")));
                }
            }
        }
        return summaries;
    }

    public boolean updateStatus(int orderNo, OrderStatus newStatus) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, newStatus.name());
            pst.setInt(2, orderNo);
            return pst.executeUpdate() > 0;
        }
    }
}
