package com.quickbite.repository;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.quickbite.model.AddOn;

public class AddOnRepository {
    private static final String BASE_STRING = "SELECT addon_id, " +
            "NAME, extra_price " +
            "FROM add_on ";

    private AddOn maprowAddOn(ResultSet rs) throws SQLException {
        AddOn addOn = new AddOn();
        addOn.setId(rs.getInt("addon_id"));
        addOn.setName(rs.getString("NAME"));
        addOn.setPrice(rs.getDouble("extra_price"));
        return addOn;
    }

    public AddOn save(AddOn addOn) {
        String sql = "INSERT INTO add_on(NAME, extra_price) VALUES(?,?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);) {
            pst.setString(1, addOn.getName());
            pst.setDouble(2, addOn.getPrice());

            if (pst.executeUpdate() != 1)
                throw new SQLException("No add on item inserted.");

            try (ResultSet key = pst.getGeneratedKeys()) {
                if (key.next())
                    addOn.setId(key.getInt(1));
                else
                    throw new SQLException("No add on ID was generated.");

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return addOn;
    }

    public List<AddOn> findAll() {
        String sql = BASE_STRING + "WHERE available = 1";

        List<AddOn> addOns = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                addOns.add(maprowAddOn(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return addOns;
    }

    public AddOn findById(int addOnId) throws SQLException {
        String sql = BASE_STRING + "WHERE addon_id = ? and available = 1";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, addOnId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next())
                    return maprowAddOn(rs);
            }
        }
        throw new SQLException("No record found matching ID: " + addOnId);
    }

    public AddOn findByName(String addOnName) throws SQLException {
        String sql = BASE_STRING + "WHERE NAME = ? AND available = 1";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, addOnName);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next())
                    return maprowAddOn(rs);
            }
        }
        throw new SQLException("No record found matching Name: " + addOnName);
    }

    public boolean updatePrice(int addOnId, double newPrice) {
        String sql = "UPDATE add_on SET extra_price = ? WHERE addon_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDouble(1, newPrice);
            pst.setInt(2, addOnId);
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateAvailability(int addOnId, boolean isAvailable) {
        String sql = "UPDATE add_on SET available = ? WHERE addon_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, isAvailable ? 1 : 0);
                pst.setInt(2, addOnId);
                int rowsAffected = pst.executeUpdate();
                return rowsAffected > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        return false;
    }

    public boolean delete(int addOnId) {
        return updateAvailability(addOnId, false);
    }
}
