package com.quickbite.repository;

import java.util.ArrayList;
import java.util.List;

import com.quickbite.service.CashPayment;
import com.quickbite.service.EWalletPayment;
import com.quickbite.service.Payment;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.Statement;

public class PaymentRepository {

    private final CashPaymentRepository cashPayments = new CashPaymentRepository();
    private final EWalletPaymentRepository eWalletPayments = new EWalletPaymentRepository();

    private static final String BASE_STRING = "SELECT p.payment_id AS payment_id, p.amount AS amount, p.paid_at AS paid_at, p.payment_type AS payment_type, "
            +
            "c.amount_tendered AS amount_tendered, c.change_given AS change_given, " +
            "e.provider AS provider, e.reference_no AS reference_no " +
            "FROM payment p " +
            "LEFT JOIN cash_payment c ON p.payment_id = c.payment_id " +
            "LEFT JOIN ewallet_payment e ON p.payment_id = e.payment_id ";

    public Payment mapRowToPayment(ResultSet rs) throws SQLException {
        String paymentType = rs.getString("payment_type");
        Payment payment = switch (paymentType) {

            case "CASH" -> new CashPayment(rs.getDouble("amount_tendered"));

            case "EWALLET" -> new EWalletPayment(rs.getString("provider"), rs.getString("reference_no"));

            default -> throw new SQLException("Unknown payment type");
        };
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setAmount(rs.getDouble("amount"));
        return payment;
    }

    public int saveForOrder(int orderNo, Payment payment) throws SQLException {
        String sql = "INSERT INTO payment(order_no, payment_type, amount) VALUES(?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int paymentId;

                try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    conn.setAutoCommit(false);

                    String paymentType = "";

                    if (payment instanceof CashPayment)
                        paymentType = "CASH";
                    else if (payment instanceof EWalletPayment)
                        paymentType = "EWALLET";
                    else
                        throw new IllegalArgumentException(
                                "Unsupported payment type: " + payment.getClass().getName());

                    pst.setInt(1, orderNo);
                    pst.setString(2, paymentType);
                    pst.setDouble(3, payment.getAmount());

                    if (pst.executeUpdate() != 1) {
                        throw new SQLException("Payment row was not inserted.");
                    }
                    try (ResultSet key = pst.getGeneratedKeys()) {
                        if (!key.next())
                            throw new SQLException("No payment ID was generated.");

                        paymentId = key.getInt(1);
                    }
                }

                if (payment instanceof CashPayment cash) {
                    double changeGiven = cash.getAmountTendered() - payment.getAmount();
                    cashPayments.save(paymentId, cash, conn, payment.getAmount());
                }

                else if (payment instanceof EWalletPayment eWallet) {
                    // Implement logic using EWalletPaymentRepository here
                }

                conn.commit();
                payment.setPaymentId(paymentId);
                return paymentId;

            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    public Payment findByOrderNo(int orderNo) throws SQLException {
        String sql = BASE_STRING + "WHERE p.order_no = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, orderNo);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next())
                    return mapRowToPayment(rs);
            }
        }
        return null;
    }
}
