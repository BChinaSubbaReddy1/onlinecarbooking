package com.carbooking.dao;

import com.carbooking.model.Car;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CarDAO - handles all CRUD operations for the cars table.
 */
public class CarDAO {

    private final Connection conn;

    public CarDAO() throws SQLException {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    /** Returns all cars */
    public List<Car> findAll() throws SQLException {
        List<Car> list = new ArrayList<>();
        String sql = "SELECT * FROM cars ORDER BY brand, model";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Returns only available cars */
    public List<Car> findAvailable() throws SQLException {
        List<Car> list = new ArrayList<>();
        String sql = "SELECT * FROM cars WHERE available = 1 ORDER BY brand, model";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Filters by vehicle type */
    public List<Car> findByType(String type) throws SQLException {
        List<Car> list = new ArrayList<>();
        String sql = "SELECT * FROM cars WHERE type = ? ORDER BY brand";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Retrieves a single car by ID */
    public Car findById(int id) throws SQLException {
        String sql = "SELECT * FROM cars WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    /** Marks a car as unavailable (booked) */
    public void setAvailability(int carId, boolean available) throws SQLException {
        String sql = "UPDATE cars SET available = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, available ? 1 : 0);
            ps.setInt(2, carId);
            ps.executeUpdate();
        }
    }

    private Car mapRow(ResultSet rs) throws SQLException {
        return new Car(
            rs.getInt("id"),
            rs.getString("brand"),
            rs.getString("model"),
            rs.getString("type"),
            rs.getString("fuel_type"),
            rs.getInt("year"),
            rs.getDouble("daily_rate"),
            rs.getInt("available") == 1,
            rs.getString("plate_number")
        );
    }
}
