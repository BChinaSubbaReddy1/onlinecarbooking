package com.carbooking.dao;

import com.carbooking.model.Payment;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * PaymentDAO - CRUD for the payments table.
 */
public class PaymentDAO {

    private final Connection conn;
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public PaymentDAO() throws SQLException {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    /** Persists a new payment record and returns its generated ID */
    public int create(Payment p) throws SQLException {
        String sql =
            "INSERT INTO payments (booking_id, amount, method, status, transaction_id, payment_date) " +
            "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, p.getBookingId());
            ps.setDouble(2, p.getAmount());
            ps.setString(3, p.getMethod().name());
            ps.setString(4, p.getStatus().name());
            ps.setString(5, p.getTransactionId());
            ps.setString(6, DATE_FMT.format(p.getPaymentDate() != null ? p.getPaymentDate() : new Date()));
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
            return -1;
        }
    }

    /** Updates payment status and transaction ID after gateway response */
    public void updateStatus(int paymentId, Payment.Status status, String txnId) throws SQLException {
        String sql = "UPDATE payments SET status = ?, transaction_id = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, txnId);
            ps.setInt   (3, paymentId);
            ps.executeUpdate();
        }
    }

    /** Retrieves a payment by ID */
    public Payment findById(int id) throws SQLException {
        String sql = "SELECT * FROM payments WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    /** Retrieves a payment by booking ID */
    public Payment findByBookingId(int bookingId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE booking_id = ? ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment(
            rs.getInt("id"),
            rs.getInt("booking_id"),
            rs.getDouble("amount"),
            Payment.Method.valueOf(rs.getString("method"))
        );
        p.setStatus(Payment.Status.valueOf(rs.getString("status")));
        p.setTransactionId(rs.getString("transaction_id"));
        return p;
    }
}
