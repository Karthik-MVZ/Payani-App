package com.payani.service;

import com.payani.dao.DriverDao;

import java.util.Optional;

public class DriverService {

    private final DriverDao driverDao = new DriverDao();

    public Optional<String> assignDriver(String cabType) {
        return driverDao.findAnyActiveByCabType(cabType);
    }
}
