package com.quickbite.repository;

import com.quickbite.model.Order;
import com.quickbite.model.enums.OrderStatus;

import java.util.ArrayList;
import java.util.List;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.Statement;
import com.quickbite.model.MenuItem;
import com.quickbite.model.enums.OrderStatus;
import com.quickbite.model.DiningTable;

public class OrderRepository {

    private static final String BASE_STRING = "SELECT o.order_no AS order_no, " +
            "o.order_type AS order_type, " +
            "o.STATUS AS order_status, " +
            "dt.table_no AS table_no, " +
            "o.created_at AS order_time, " +
            "dt.capacity " +
            "FROM orders o " +
            "LEFT JOIN dining_table dt ON o.table_no = dt.table_no ";

    private Order mapRow(ResultSet rs) throws SQLException {
        Order newOrder = new Order(rs.getInt("order_no"), rs.getString("order_type"));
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
}
