package com.quickbite.repository;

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

    private static final String BASE_STRING = "SELECT p.payment_id AS payment_id, p.user_id AS user_id, p.amount AS amount, p.paid_at AS paid_at, p.payment_type AS payment_type, "
            +
            "c.amount_tendered AS amount_tendered, c.change_given AS change_given, " +
            "e.provider AS provider, e.reference_no AS reference_no " +
            "FROM payment p " +
            "LEFT JOIN cash_payment c ON p.payment_id = c.payment_id " +
            "LEFT JOIN ewallet_payment e ON p.payment_id = e.payment_id ";

    public Payment mapRowToPayment(ResultSet rs) throws SQLException {
        String paymentType = rs.getString("payment_type");
        Payment payment = switch (paymentType) {

            case "CASH" -> new CashPayment(rs.getBigDecimal("amount_tendered"));

            case "EWALLET" -> new EWalletPayment(rs.getString("provider"), rs.getString("reference_no"));

            default -> throw new SQLException("Unknown payment type");
        };
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setAmount(rs.getBigDecimal("amount"));
        return payment;
    }

    public int saveForOrder(int orderNo, Payment payment) throws SQLException {
        int userId = findOrderUserId(orderNo);
        return saveForOrder(orderNo, userId, payment);
    }

    public int saveForOrder(int orderNo, int userId, Payment payment) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int paymentId = saveForOrder(orderNo, userId, payment, conn);
                conn.commit();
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

    /** Saves a payment and its subtype row using an existing JDBC connection for transaction support. */
    public int saveForOrder(int orderNo, int userId, Payment payment, Connection conn) throws SQLException {
        String sql = "INSERT INTO payment(user_id, order_no, payment_type, amount) VALUES(?,?,?,?)";
        int paymentId;

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            String paymentType;
            if (payment instanceof CashPayment) {
                paymentType = "CASH";
            } else if (payment instanceof EWalletPayment) {
                paymentType = "EWALLET";
            } else {
                throw new IllegalArgumentException(
                        "Unsupported payment type: " + payment.getClass().getName());
            }

            pst.setInt(1, userId);
            pst.setInt(2, orderNo);
            pst.setString(3, paymentType);
            pst.setBigDecimal(4, payment.getAmount());

            if (pst.executeUpdate() != 1) {
                throw new SQLException("Payment row was not inserted.");
            }
            try (ResultSet key = pst.getGeneratedKeys()) {
                if (!key.next()) {
                    throw new SQLException("No payment ID was generated.");
                }
                paymentId = key.getInt(1);
            }
        }

        if (payment instanceof CashPayment cash) {
            cashPayments.save(paymentId, cash, conn, payment.getAmount());
        } else if (payment instanceof EWalletPayment eWallet) {
            eWalletPayments.save(paymentId, eWallet, conn);
        }

        payment.setPaymentId(paymentId);
        return paymentId;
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

    private int findOrderUserId(int orderNo) throws SQLException {
        String sql = "SELECT user_id FROM orders WHERE order_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, orderNo);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        }
        throw new SQLException("Order not found for order number: " + orderNo);
    }
}
