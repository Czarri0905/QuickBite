package com.quickbite.repository;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {

    private static final String BASE_STRING = "SELECT category_id, NAME FROM category ";

    public int save(String categoryName) throws SQLException {
        String sql = "INSERT INTO category(NAME) VALUES(?)";
        int categoryId = 0;

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, categoryName);

            if (pst.executeUpdate() != 1)
                throw new SQLException("No category inserted");

            try (ResultSet key = pst.getGeneratedKeys()) {
                if (key.next()) {
                    categoryId = key.getInt(1);
                } else {
                    throw new SQLException("Category was inserted, but no generated ID was returned.");
                }
            }
        }
        return categoryId;
    }

    public String findById(int categoryId) throws SQLException {
        String sql = BASE_STRING + "WHERE category_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, categoryId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next())
                    return rs.getString("NAME");
            }
        }
        throw new SQLException("No record found matching category ID: " + categoryId);
    }

    public record CategoryItem(int id, String name) {
        @Override
        public String toString() {
            return name;
        }
    }

    public List<String> findAll() throws SQLException {
        String sql = BASE_STRING + "ORDER BY category_id";
        List<String> categoryList = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                categoryList.add(rs.getString("NAME"));
            }
            return categoryList;
        }
    }

    public List<CategoryItem> findAllWithIds() throws SQLException {
        String sql = BASE_STRING + "ORDER BY category_id";
        List<CategoryItem> categoryList = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                categoryList.add(new CategoryItem(rs.getInt("category_id"), rs.getString("NAME")));
            }
            return categoryList;
        }
    }
}
