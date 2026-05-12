package com.payani.dao;

import com.payani.config.DBConnection;
import com.payani.model.RideBooking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BookingDao {

    public boolean createBooking(RideBooking booking) {
        String query = """
                INSERT INTO bookings(booking_id, user_email, pickup, drop_point, cab_type, distance_km, fare_amount, trip_time, status, driver_name)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, booking.getBookingId());
            statement.setString(2, booking.getUserEmail());
            statement.setString(3, booking.getPickup());
            statement.setString(4, booking.getDropPoint());
            statement.setString(5, booking.getCabType());
            statement.setDouble(6, booking.getDistanceKm());
            statement.setDouble(7, booking.getFareAmount());
            statement.setTimestamp(8, Timestamp.valueOf(booking.getTripTime()));
            statement.setString(9, booking.getStatus());
            statement.setString(10, booking.getDriverName());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to create booking.", e);
        }
    }

    public List<RideBooking> findByUserEmail(String email) {
        String query = "SELECT * FROM bookings WHERE user_email = ? ORDER BY trip_time DESC";
        List<RideBooking> bookings = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(map(rs));
                }
            }
            return bookings;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch user bookings.", e);
        }
    }

    public List<RideBooking> findAll() {
        String query = "SELECT * FROM bookings ORDER BY created_at DESC";
        List<RideBooking> bookings = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                bookings.add(map(rs));
            }
            return bookings;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch all bookings.", e);
        }
    }

    public boolean cancelByUser(String bookingId, String userEmail) {
        String query = """
                UPDATE bookings
                SET status = 'CANCELLED'
                WHERE booking_id = ?
                  AND user_email = ?
                  AND status NOT IN ('COMPLETED', 'CANCELLED')
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, bookingId);
            statement.setString(2, userEmail);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to cancel booking.", e);
        }
    }

    public boolean updateStatusAndDriver(String bookingId, String status, String driverName) {
        String query = "UPDATE bookings SET status = ?, driver_name = ? WHERE booking_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, status);
            statement.setString(2, driverName);
            statement.setString(3, bookingId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update booking status.", e);
        }
    }

    private RideBooking map(ResultSet rs) throws SQLException {
        return new RideBooking(
                rs.getString("booking_id"),
                rs.getString("user_email"),
                rs.getString("pickup"),
                rs.getString("drop_point"),
                rs.getString("cab_type"),
                rs.getDouble("distance_km"),
                rs.getDouble("fare_amount"),
                rs.getTimestamp("trip_time").toLocalDateTime(),
                rs.getString("status"),
                rs.getString("driver_name")
        );
    }
}
