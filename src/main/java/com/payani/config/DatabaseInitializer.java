package com.payani.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private static volatile boolean initialized;

    private DatabaseInitializer() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        synchronized (DatabaseInitializer.class) {
            if (initialized) {
                return;
            }

            try (Connection connection = DBConnection.getConnection();
                 Statement statement = connection.createStatement()) {

                statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id BIGSERIAL PRIMARY KEY,
                        full_name VARCHAR(100) NOT NULL,
                        email VARCHAR(120) NOT NULL UNIQUE,
                        phone VARCHAR(20) NOT NULL,
                        password VARCHAR(120) NOT NULL,
                        role VARCHAR(20) NOT NULL DEFAULT 'USER',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);

                statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS drivers (
                        id BIGSERIAL PRIMARY KEY,
                        driver_name VARCHAR(100) NOT NULL,
                        phone VARCHAR(20) NOT NULL,
                        cab_type VARCHAR(30) NOT NULL,
                        is_active BOOLEAN DEFAULT TRUE
                    )
                """);

                statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS bookings (
                        booking_id VARCHAR(20) PRIMARY KEY,
                        user_email VARCHAR(120) NOT NULL,
                        pickup VARCHAR(120) NOT NULL,
                        drop_point VARCHAR(120) NOT NULL,
                        cab_type VARCHAR(30) NOT NULL,
                        distance_km DECIMAL(10,2) NOT NULL,
                        fare_amount DECIMAL(10,2) NOT NULL,
                        trip_time TIMESTAMP NOT NULL,
                        status VARCHAR(20) NOT NULL,
                        driver_name VARCHAR(100),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);

                seedUsers(connection);
                seedDrivers(connection);
                initialized = true;
            } catch (SQLException e) {
                throw new IllegalStateException("Failed to initialize database.", e);
            }
        }
    }

    private static void seedUsers(Connection connection) throws SQLException {
        insertUserIfMissing(connection, "Admin", "admin@payani.com", "9999999999", "Admin@123", "ADMIN");
        insertUserIfMissing(connection, "Karthik", "karthik@payani.com", "9876543210", "Karthi123", "USER");
    }

    private static void insertUserIfMissing(Connection connection, String fullName, String email, String phone, String password, String role) throws SQLException {
        try (PreparedStatement check = connection.prepareStatement("SELECT 1 FROM users WHERE email = ?")) {
            check.setString(1, email.toLowerCase());
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO users(full_name, email, phone, password, role) VALUES (?, ?, ?, ?, ?)")) {
            insert.setString(1, fullName);
            insert.setString(2, email.toLowerCase());
            insert.setString(3, phone);
            insert.setString(4, password);
            insert.setString(5, role);
            insert.executeUpdate();
        }
    }

    private static void seedDrivers(Connection connection) throws SQLException {
        try (PreparedStatement check = connection.prepareStatement("SELECT COUNT(*) FROM drivers");
             ResultSet rs = check.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        insertDriver(connection, "Dinesh", "9000000001", "Mini");
        insertDriver(connection, "Ravi", "9000000002", "Sedan");
        insertDriver(connection, "Sathya", "9000000003", "SUV");
        insertDriver(connection, "Meena", "9000000004", "Mini");
    }

    private static void insertDriver(Connection connection, String name, String phone, String cabType) throws SQLException {
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO drivers(driver_name, phone, cab_type, is_active) VALUES (?, ?, ?, TRUE)")) {
            insert.setString(1, name);
            insert.setString(2, phone);
            insert.setString(3, cabType);
            insert.executeUpdate();
        }
    }
}
