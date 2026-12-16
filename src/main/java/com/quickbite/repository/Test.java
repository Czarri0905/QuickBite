package com.quickbite.repository;

import java.sql.Connection;

import java.sql.SQLException;

import com.quickbite.service.CashPayment;
import com.quickbite.service.EWalletPayment;
import com.quickbite.service.Payment;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Test {
    public static void main(String[] args) {

        // String sql = "SELECT * FROM menu_item;";
        // try(Connection conn = DatabaseConnection.getConnection();
        // PreparedStatement pst = conn.prepareStatement(sql);
        // ResultSet rs = pst.executeQuery();
        // ) {
        //     while (rs.next()) {
        //         System.out.println("ID: " + rs.getInt("item_id") + ", Name: " + rs.getString("name") + ", Price: " + rs.getDouble("price") + ", Available: " + rs.getInt("available"));
        //     }
        // }
        // catch(SQLException e) {
        //     e.printStackTrace();
        // }


        Payment payment = new CashPayment(313);
        String text = "";

        if (payment instanceof CashPayment)
            text = "Cash payment";
        else if (payment instanceof EWalletPayment)
            text = "E-wallet payment";
        
        System.out.println(text);
    }
}
