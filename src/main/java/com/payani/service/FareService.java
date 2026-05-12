package com.payani.service;

public class FareService {

    public double calculateFare(String cabType, double distanceKm) {
        double normalizedDistance = Math.max(0, distanceKm);
        String type = cabType == null ? "" : cabType.trim().toLowerCase();

        double base;
        double perKm;
        switch (type) {
            case "mini" -> {
                base = 50;
                perKm = 12;
            }
            case "sedan" -> {
                base = 80;
                perKm = 15;
            }
            case "suv" -> {
                base = 120;
                perKm = 20;
            }
            default -> {
                base = 60;
                perKm = 14;
            }
        }

        return round(base + (normalizedDistance * perKm));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
