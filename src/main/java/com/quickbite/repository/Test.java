package com.quickbite.repository;

import java.sql.Connection;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Test {
    public static void main(String[] args) {
        String sql = "SELECT * FROM menu_item;";
        try(Connection conn = DatabaseConnection.getConnection();
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();
        ) {
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("item_id") + ", Name: " + rs.getString("name") + ", Price: " + rs.getDouble("price") + ", Available: " + rs.getInt("available"));
            }
        }
        catch(SQLException e) {
            e.printStackTrace();
        }
    }
}
