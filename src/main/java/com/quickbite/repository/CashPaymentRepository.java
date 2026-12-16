package com.quickbite.repository;

import com.quickbite.service.CashPayment;
import com.quickbite.service.Payment;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;

public class CashPaymentRepository {

    private static final String BASE_STRING = "SELECT  payment_id, amount_tendered, " +
            "change_given FROM cash_payment ";

    public void save(int paymentId, CashPayment cashPayment, Connection conn, double amountDue) throws SQLException {
        String sql = "INSERT INTO cash_payment VALUES(?,?,?)";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, paymentId);
            pst.setDouble(2, cashPayment.getAmountTendered());
            pst.setBigDecimal(3, cashPayment.getChange(amountDue));
            pst.executeLargeUpdate();
        }
    }

    public Payment findByPaymentId(int paymentId) throws SQLException {
        String sql = "SELECT payment_id, amount_tendered, change_given " +
                "FROM cash_payment WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, paymentId);
            Payment cashPayment;

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    cashPayment = new CashPayment(rs.getDouble("amount_tendered"));
                    return cashPayment;
                }
            }
        }
        throw new SQLException("No cash payment record found on payment ID: " + paymentId);
    }
}
