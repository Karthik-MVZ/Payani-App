package com.payani.service;

import com.payani.config.DatabaseInitializer;
import com.payani.dao.BookingDao;
import com.payani.model.RideBooking;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

public class BookingService {

    private final BookingDao bookingDao = new BookingDao();
    private final FareService fareService = new FareService();
    private final DriverService driverService = new DriverService();

    public BookingService() {
        DatabaseInitializer.initialize();
    }

    public String createBooking(String userEmail, String pickup, String dropPoint, String cabType, String tripTime, String distanceKmValue) {
        if (isBlank(userEmail) || isBlank(pickup) || isBlank(dropPoint) || isBlank(cabType) || isBlank(tripTime) || isBlank(distanceKmValue)) {
            return "All booking fields are required.";
        }

        if (pickup.trim().equalsIgnoreCase(dropPoint.trim())) {
            return "Pickup and Drop locations must be different.";
        }

        double distanceKm;
        try {
            distanceKm = Double.parseDouble(distanceKmValue);
        } catch (NumberFormatException e) {
            return "Distance must be a valid number.";
        }

        if (distanceKm <= 0) {
            return "Distance must be greater than zero.";
        }

        LocalDateTime scheduledTime;
        try {
            scheduledTime = LocalDateTime.parse(tripTime);
        } catch (DateTimeParseException e) {
            return "Invalid trip time format.";
        }

        if (scheduledTime.isBefore(LocalDateTime.now())) {
            return "Trip time cannot be in the past.";
        }

        double fare = fareService.calculateFare(cabType, distanceKm);
        String assignedDriver = driverService.assignDriver(cabType).orElse("Driver Pending");
        String status = "Driver Pending".equals(assignedDriver) ? "BOOKED" : "ASSIGNED";

        RideBooking booking = new RideBooking(
                "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                userEmail,
                pickup.trim(),
                dropPoint.trim(),
                cabType.trim(),
                distanceKm,
                fare,
                scheduledTime,
                status,
                assignedDriver
        );

        bookingDao.createBooking(booking);
        return null;
    }

    public List<RideBooking> userBookings(String userEmail) {
        return bookingDao.findByUserEmail(userEmail);
    }

    public boolean cancelBooking(String bookingId, String userEmail) {
        return bookingDao.cancelByUser(bookingId, userEmail);
    }

    public List<RideBooking> allBookings() {
        return bookingDao.findAll();
    }

    public boolean adminUpdateBooking(String bookingId, String status, String driverName) {
        if (isBlank(bookingId) || isBlank(status)) {
            return false;
        }

        String normalizedDriver = isBlank(driverName) ? "Driver Pending" : driverName.trim();
        return bookingDao.updateStatusAndDriver(bookingId, status.trim().toUpperCase(), normalizedDriver);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
