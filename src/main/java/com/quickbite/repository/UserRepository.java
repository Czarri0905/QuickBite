package com.quickbite.repository;

import com.quickbite.model.User;
import com.quickbite.service.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    private static final String BASE_SELECT =
            "SELECT user_id, full_name, username, email, password, created_at FROM users ";

    private User mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new User(
                rs.getInt("user_id"),
                rs.getString("full_name"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("password"),
                ts != null ? ts.toLocalDateTime() : null);
    }

    public User save(User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, username, email, password) VALUES (?, ?, ?, ?)";
        String hashedPassword = PasswordHasher.isHashed(user.getPassword())
                ? user.getPassword()
                : PasswordHasher.hash(user.getPassword());

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, user.getFullName());
            pst.setString(2, user.getUsername());
            pst.setString(3, user.getEmail());
            pst.setString(4, hashedPassword);

            if (pst.executeUpdate() != 1) {
                throw new SQLException("Creating user failed, no rows affected.");
            }

            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserId(keys.getInt(1));
                    user.setPassword(hashedPassword);
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }
        }
        return user;
    }

    public User findById(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public User findByUsername(String username) throws SQLException {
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

    public User findByEmail(String email) throws SQLException {
        String sql = BASE_SELECT + "WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, email);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public User findByUsernameOrEmail(String identifier) throws SQLException {
        String sql = BASE_SELECT + "WHERE username = ? OR email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, identifier);
            pst.setString(2, identifier);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByUsername(String username) throws SQLException {
        return findByUsername(username) != null;
    }

    public boolean existsByEmail(String email) throws SQLException {
        return findByEmail(email) != null;
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(BASE_SELECT);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    /**
     * Authenticates a user by username or email and verifies the plaintext password
     * against the stored salted PBKDF2 hash in Java (never in SQL).
     */
    public User authenticate(String usernameOrEmail, String plainPassword) throws SQLException {
        User user = findByUsernameOrEmail(usernameOrEmail);
        if (user == null || plainPassword == null) {
            return null;
        }
        String stored = user.getPassword();
        if (PasswordHasher.isHashed(stored)) {
            return PasswordHasher.verify(plainPassword, stored) ? user : null;
        }
        if (stored != null && stored.equals(plainPassword)) {
            user.setPassword(plainPassword);
            update(user);
            return user;
        }
        return null;
    }

    public boolean update(User user) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, username = ?, email = ?, password = ? WHERE user_id = ?";
        String hashedPassword = PasswordHasher.isHashed(user.getPassword())
                ? user.getPassword()
                : PasswordHasher.hash(user.getPassword());

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, user.getFullName());
            pst.setString(2, user.getUsername());
            pst.setString(3, user.getEmail());
            pst.setString(4, hashedPassword);
            pst.setInt(5, user.getUserId());

            boolean updated = pst.executeUpdate() > 0;
            if (updated) {
                user.setPassword(hashedPassword);
            }
            return updated;
        }
    }

    public boolean delete(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);
            return pst.executeUpdate() > 0;
        }
    }
}
