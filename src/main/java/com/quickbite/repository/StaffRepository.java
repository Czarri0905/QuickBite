package com.quickbite.repository;

import com.quickbite.model.Staff;
import com.quickbite.service.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class StaffRepository {

    private static final String BASE_SELECT =
            "SELECT staff_id, full_name, username, password, active, created_at, role FROM staff ";

    private Staff mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Staff(
                rs.getInt("staff_id"),
                rs.getString("full_name"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getInt("active") == 1,
                ts != null ? ts.toLocalDateTime() : null,
                rs.getString("role"));
    }

    public Staff save(Staff staff) throws SQLException {
        String sql = "INSERT INTO staff (full_name, username, password, active, role) VALUES (?, ?, ?, ?, ?)";
        String hashedPassword = PasswordHasher.isHashed(staff.getPassword())
                ? staff.getPassword()
                : PasswordHasher.hash(staff.getPassword());

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, staff.getFullName());
            pst.setString(2, staff.getUsername());
            pst.setString(3, hashedPassword);
            pst.setInt(4, staff.isActive() ? 1 : 0);
            pst.setString(5, staff.getRole());

            if (pst.executeUpdate() != 1) {
                throw new SQLException("Creating staff member failed, no rows affected.");
            }

            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    staff.setStaffId(keys.getInt(1));
                    staff.setPassword(hashedPassword);
                } else {
                    throw new SQLException("Creating staff member failed, no ID obtained.");
                }
            }
        }
        return staff;
    }

    public Staff findById(int staffId) throws SQLException {
        String sql = BASE_SELECT + "WHERE staff_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, staffId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Staff findByUsername(String username) throws SQLException {
        String sql = BASE_SELECT + "WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, username);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Staff> findAll() throws SQLException {
        String sql = BASE_SELECT + "WHERE active = 1";
        List<Staff> staffList = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                staffList.add(mapRow(rs));
            }
        }
        return staffList;
    }

    public List<Staff> findByRole(String role) throws SQLException {
        String sql = BASE_SELECT + "WHERE active = 1 AND role = ?";
        List<Staff> staffList = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, role);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    staffList.add(mapRow(rs));
                }
            }
        }
        return staffList;
    }

    /** Authenticates an active staff member using PBKDF2 password verification (with legacy plaintext migration). */
    public Staff authenticate(String username, String plainPassword) throws SQLException {
        Staff staff = findByUsername(username);
        if (staff == null || !staff.isActive() || plainPassword == null) {
            return null;
        }
        String stored = staff.getPassword();
        if (PasswordHasher.isHashed(stored)) {
            return PasswordHasher.verify(plainPassword, stored) ? staff : null;
        }
        if (stored != null && stored.equals(plainPassword)) {
            staff.setPassword(plainPassword);
            update(staff);
            return staff;
        }
        return null;
    }

    public boolean update(Staff staff) throws SQLException {
        String sql = "UPDATE staff SET full_name = ?, username = ?, password = ?, active = ?, role = ? WHERE staff_id = ?";
        String hashedPassword = PasswordHasher.isHashed(staff.getPassword())
                ? staff.getPassword()
                : PasswordHasher.hash(staff.getPassword());

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, staff.getFullName());
            pst.setString(2, staff.getUsername());
            pst.setString(3, hashedPassword);
            pst.setInt(4, staff.isActive() ? 1 : 0);
            pst.setString(5, staff.getRole());
            pst.setInt(6, staff.getStaffId());

            boolean updated = pst.executeUpdate() > 0;
            if (updated) {
                staff.setPassword(hashedPassword);
            }
            return updated;
        }
    }

    public boolean setActive(int staffId, boolean active) throws SQLException {
        String sql = "UPDATE staff SET active = ? WHERE staff_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, active ? 1 : 0);
            pst.setInt(2, staffId);
            return pst.executeUpdate() > 0;
        }
    }

    public boolean delete(int staffId) throws SQLException {
        return setActive(staffId, false);
    }
}
