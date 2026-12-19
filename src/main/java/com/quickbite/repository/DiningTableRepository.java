package com.quickbite.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.quickbite.model.DiningTable;

import com.quickbite.model.enums.TableStatus;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Connection;
import java.util.ArrayList;

public class DiningTableRepository {

    private static final String BASE_STRING = "SELECT table_no, " +
            "capacity, STATUS, expected_free_time, is_active " +
            "FROM dining_table ";

    private DiningTable mapRowDiningTable(ResultSet rs) throws SQLException {
        DiningTable newTable = new DiningTable(rs.getInt("table_no"), rs.getInt("capacity"));
        newTable.setStatus(TableStatus.valueOf(rs.getString("STATUS")));
        Timestamp ts = rs.getTimestamp("expected_free_time");
        if (ts != null)
            newTable.setExpectedFreeTime(ts.toLocalDateTime());
        newTable.setActive(rs.getBoolean("is_active"));
        return newTable;
    }

    public DiningTable save(DiningTable table) throws SQLException {
        String sql = "INSERT INTO dining_table" +
                "(table_no, capacity, status, expected_free_time) " +
                "VALUES(?,?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, table.getTableNo());
            pst.setInt(2, table.getCapacity());
            pst.setString(3, table.getStatus().name());

            LocalDateTime freeTime = table.getExpectedFreeTime();

            if (freeTime == null)
                pst.setNull(4, java.sql.Types.TIMESTAMP);
            else
                pst.setTimestamp(4, Timestamp.valueOf(freeTime));

            if (pst.executeUpdate() != 1)
                throw new SQLException("Saving dining table failed; no row was inserted.");
        }
        return table;
    }

    public List<DiningTable> findAll() {
        List<DiningTable> tables = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(BASE_STRING + "WHERE is_active = 1");
                ResultSet rs = pst.executeQuery()) {
            while (rs.next())
                tables.add(mapRowDiningTable(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    public List<DiningTable> findAllIncludingInactive() {
        List<DiningTable> tables = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(BASE_STRING);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next())
                tables.add(mapRowDiningTable(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    public DiningTable findByTableNo(int tableNo) throws SQLException {
        String sql = BASE_STRING + "WHERE is_active = 1 AND table_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, tableNo);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next())
                    return mapRowDiningTable(rs);
            }
        }
        throw new SQLException("No table record found matching Table No.: " + tableNo);
    }

    public List<DiningTable> findAvailableByPartySize(int partySize) {
        String sql = BASE_STRING + "WHERE is_active = 1 AND STATUS = 'AVAILABLE' AND capacity >= ?";
        List<DiningTable> availableTables = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, partySize);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next())
                    availableTables.add(mapRowDiningTable(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return availableTables;
    }

    public boolean updateStatus(int tableNo, TableStatus status, LocalDateTime expectedFreeTime) {
        String sql = "UPDATE dining_table SET STATUS = ?, expected_free_time = ? " +
                "WHERE table_no = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, status.name());
                
                if (expectedFreeTime == null)
                    pst.setNull(2, java.sql.Types.TIMESTAMP);
                else
                    pst.setTimestamp(2, Timestamp.valueOf(expectedFreeTime));

                pst.setInt(3, tableNo);

                return pst.executeUpdate() > 0;

            } catch (SQLException e) {
                e.printStackTrace();
            }
        return false;
    }

    public boolean setActive(int table_no, boolean isActive) {
        String sql = "UPDATE dining_table SET is_active = ? WHERE table_no = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, isActive ? 1 : 0);
                pst.setInt(2, table_no);
                int rowsAffected = pst.executeUpdate();
                return rowsAffected > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        return false;
    }

    public boolean delete(int tableNo) {
        return setActive(tableNo, false);
    }
}
