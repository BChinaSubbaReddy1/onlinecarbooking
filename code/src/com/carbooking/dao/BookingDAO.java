package com.carbooking.dao;

import com.carbooking.model.Booking;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * BookingDAO - CRUD for bookings table.
 * Demonstrates ResultSet iteration and date handling via JDBC.
 */
public class BookingDAO {

    private final Connection conn;
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd");

    public BookingDAO() throws SQLException {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    /** Creates a new booking and returns its generated ID */
    public int create(Booking b) throws SQLException {
        String sql =
            "INSERT INTO bookings " +
            "(user_id, car_id, car_name, from_date, to_date, days, daily_rate," +
            " subtotal, tax, total_amount, status, pickup_location, payment_method) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1,  b.getUserId());
            ps.setInt   (2,  b.getCarId());
            ps.setString(3,  b.getCarName());
            ps.setString(4,  DATE_FMT.format(b.getFromDate()));
            ps.setString(5,  DATE_FMT.format(b.getToDate()));
            ps.setInt   (6,  b.getDays());
            ps.setDouble(7,  b.getDailyRate());
            ps.setDouble(8,  b.getSubtotal());
            ps.setDouble(9,  b.getTax());
            ps.setDouble(10, b.getTotalAmount());
            ps.setString(11, b.getStatus().name());
            ps.setString(12, b.getPickupLocation());
            ps.setString(13, b.getPaymentMethod());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
            return -1;
        }
    }

    /** Returns all bookings for a given user */
    public List<Booking> findByUser(int userId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Returns a single booking by ID */
    public Booking findById(int id) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    /** Updates the status of a booking */
    public void updateStatus(int bookingId, Booking.Status status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt   (2, bookingId);
            ps.executeUpdate();
        }
    }

    /** Sets payment method on an existing booking */
    public void setPaymentMethod(int bookingId, String method) throws SQLException {
        String sql = "UPDATE bookings SET payment_method = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, method);
            ps.setInt   (2, bookingId);
            ps.executeUpdate();
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        try {
            Date from = DATE_FMT.parse(rs.getString("from_date"));
            Date to   = DATE_FMT.parse(rs.getString("to_date"));
            Booking b = new Booking(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("car_id"),
                rs.getString("car_name"),
                from, to,
                rs.getDouble("daily_rate"),
                rs.getString("pickup_location")
            );
            b.setStatus(Booking.Status.valueOf(rs.getString("status")));
            b.setPaymentMethod(rs.getString("payment_method"));
            return b;
        } catch (java.text.ParseException e) {
            throw new SQLException("Date parse error", e);
        }
    }
}
