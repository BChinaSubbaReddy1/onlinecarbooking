package com.carbooking.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseConnection - manages SQLite JDBC connectivity.
 * Uses SQLite so no external DB server is required.
 * Replace the URL / credentials to point at MySQL or PostgreSQL.
 */
public class DatabaseConnection {

    // SQLite file-based DB — zero configuration required
    private static final String DB_URL = "jdbc:sqlite:carbooking.db";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(DB_URL);
            initSchema();
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found. Add sqlite-jdbc.jar to /lib.", e);
        }
    }

    /** Singleton accessor */
    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    /** Creates tables if they do not already exist */
    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  id            INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  first_name    TEXT    NOT NULL," +
                "  last_name     TEXT    NOT NULL," +
                "  email         TEXT    UNIQUE NOT NULL," +
                "  phone         TEXT," +
                "  password      TEXT    NOT NULL," +
                "  driver_licence TEXT" +
                ")"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS cars (" +
                "  id            INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  brand         TEXT    NOT NULL," +
                "  model         TEXT    NOT NULL," +
                "  type          TEXT    NOT NULL," +
                "  fuel_type     TEXT    NOT NULL," +
                "  year          INTEGER NOT NULL," +
                "  daily_rate    REAL    NOT NULL," +
                "  available     INTEGER NOT NULL DEFAULT 1," +
                "  plate_number  TEXT    UNIQUE" +
                ")"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS bookings (" +
                "  id               INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  user_id          INTEGER NOT NULL," +
                "  car_id           INTEGER NOT NULL," +
                "  car_name         TEXT    NOT NULL," +
                "  from_date        TEXT    NOT NULL," +
                "  to_date          TEXT    NOT NULL," +
                "  days             INTEGER NOT NULL," +
                "  daily_rate       REAL    NOT NULL," +
                "  subtotal         REAL    NOT NULL," +
                "  tax              REAL    NOT NULL," +
                "  total_amount     REAL    NOT NULL," +
                "  status           TEXT    NOT NULL DEFAULT 'ACTIVE'," +
                "  pickup_location  TEXT," +
                "  payment_method   TEXT," +
                "  FOREIGN KEY (user_id) REFERENCES users(id)," +
                "  FOREIGN KEY (car_id)  REFERENCES cars(id)" +
                ")"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS payments (" +
                "  id              INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  booking_id      INTEGER NOT NULL," +
                "  amount          REAL    NOT NULL," +
                "  method          TEXT    NOT NULL," +
                "  status          TEXT    NOT NULL DEFAULT 'PENDING'," +
                "  transaction_id  TEXT," +
                "  payment_date    TEXT    NOT NULL," +
                "  FOREIGN KEY (booking_id) REFERENCES bookings(id)" +
                ")"
            );
            seedCarsIfEmpty(stmt);
        }
    }

    /** Inserts sample cars on first run */
    private void seedCarsIfEmpty(Statement stmt) throws SQLException {
        java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM cars");
        if (rs.next() && rs.getInt(1) == 0) {
            stmt.executeUpdate(
                "INSERT INTO cars (brand,model,type,fuel_type,year,daily_rate,available,plate_number) VALUES" +
                "('Maruti','Swift','Hatchback','Petrol',2023,1200,1,'AP09AB1234')," +
                "('Honda','City','Sedan','Petrol',2022,1800,1,'AP09CD5678')," +
                "('Toyota','Innova','SUV','Diesel',2021,2800,0,'AP09EF9012')," +
                "('Tata','Nexon EV','Electric','Electric',2024,2200,1,'AP09GH3456')," +
                "('Hyundai','i20','Hatchback','Petrol',2023,1400,1,'AP09IJ7890')," +
                "('Kia','Seltos','SUV','Diesel',2022,2500,1,'AP09KL2345')"
            );
        }
    }
}
