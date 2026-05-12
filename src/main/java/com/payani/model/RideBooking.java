package com.payani.model;

import java.time.LocalDateTime;

public class RideBooking {

    private final String bookingId;
    private final String userEmail;
    private final String pickup;
    private final String dropPoint;
    private final String cabType;
    private final LocalDateTime tripTime;
    private String status;
    private double distanceKm;
    private double fareAmount;
    private String driverName;

    public RideBooking(String bookingId, String userEmail, String pickup, String dropPoint, String cabType, LocalDateTime tripTime, String status) {
        this(bookingId, userEmail, pickup, dropPoint, cabType, 0.0, 0.0, tripTime, status, null);
    }

    public RideBooking(String bookingId, String userEmail, String pickup, String dropPoint, String cabType,
                       double distanceKm, double fareAmount, LocalDateTime tripTime, String status, String driverName) {
        this.bookingId = bookingId;
        this.userEmail = userEmail;
        this.pickup = pickup;
        this.dropPoint = dropPoint;
        this.cabType = cabType;
        this.distanceKm = distanceKm;
        this.fareAmount = fareAmount;
        this.tripTime = tripTime;
        this.status = status;
        this.driverName = driverName;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getPickup() {
        return pickup;
    }

    public String getDropPoint() {
        return dropPoint;
    }

    public String getCabType() {
        return cabType;
    }

    public LocalDateTime getTripTime() {
        return tripTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public double getFareAmount() {
        return fareAmount;
    }

    public void setFareAmount(double fareAmount) {
        this.fareAmount = fareAmount;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }
}
