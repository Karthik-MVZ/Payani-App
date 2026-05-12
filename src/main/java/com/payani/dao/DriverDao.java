package com.payani.dao;

import com.payani.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class DriverDao {

    public Optional<String> findAnyActiveByCabType(String cabType) {
        String query = "SELECT driver_name FROM drivers WHERE is_active = TRUE AND cab_type = ? ORDER BY RANDOM() LIMIT 1";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, cabType);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(rs.getString("driver_name"));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch active driver.", e);
        }
    }
}
