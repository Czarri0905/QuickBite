package com.quickbite.repository;

import com.quickbite.model.TransactionRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionRecordRepository {

    private static final String BASE_SELECT =
            "SELECT transaction_no, order_no, date_time, total " +
            "FROM transaction_record ";

    private TransactionRecord mapRow(ResultSet rs) throws SQLException {
        return new TransactionRecord(
                rs.getString("transaction_no"),
                rs.getTimestamp("date_time"),
                rs.getDouble("total"));
    }

    public TransactionRecord save(int orderNo, TransactionRecord record) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return save(orderNo, record, conn);
        }
    }

    /** Saves a transaction record using an existing JDBC connection for transaction support. */
    public TransactionRecord save(int orderNo, TransactionRecord record, Connection conn) throws SQLException {
        String sql = "INSERT INTO transaction_record " +
                "(transaction_no, order_no, date_time, total) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, record.getTransactionNo());
            pst.setInt(2, orderNo);
            pst.setTimestamp(3, record.getDateTime());
            pst.setDouble(4, record.getTotal());

            if (pst.executeUpdate() != 1) {
                throw new SQLException("Transaction record was not inserted.");
            }
        }
        return record;
    }

    public TransactionRecord findByOrderNo(int orderNo) throws SQLException {
        String sql = BASE_SELECT + "WHERE order_no = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, orderNo);

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<TransactionRecord> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY date_time DESC";
        List<TransactionRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                records.add(mapRow(rs));
            }
        }

        return records;
    }
}