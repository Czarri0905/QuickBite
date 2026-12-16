package com.quickbite.repository;

import com.quickbite.service.EWalletPayment;
import com.quickbite.service.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EWalletPaymentRepository {

    public void save(int paymentId, EWalletPayment eWallet, Connection conn) throws SQLException {
        String sql = "INSERT INTO ewallet_payment (payment_id, provider, reference_no) VALUES (?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, paymentId);
            pst.setString(2, eWallet.getProvider());
            pst.setString(3, eWallet.getReferenceNo());
            pst.executeUpdate();
        }
    }

    public Payment findByPaymentId(int paymentId) throws SQLException {
        String sql = "SELECT payment_id, provider, reference_no FROM ewallet_payment WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, paymentId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    EWalletPayment payment = new EWalletPayment(
                            rs.getString("provider"),
                            rs.getString("reference_no"));
                    payment.setPaymentId(rs.getInt("payment_id"));
                    return payment;
                }
            }
        }
        throw new SQLException("No e-wallet payment record found on payment ID: " + paymentId);
    }
}
