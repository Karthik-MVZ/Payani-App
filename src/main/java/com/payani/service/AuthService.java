package com.payani.service;

import com.payani.config.DatabaseInitializer;
import com.payani.dao.UserDao;
import com.payani.model.User;

import java.util.Optional;

public class AuthService {

    private final UserDao userDao = new UserDao();

    public AuthService() {
        DatabaseInitializer.initialize();
    }

    public String register(String fullName, String email, String phone, String password, String confirmPassword) {
        if (isBlank(fullName) || isBlank(email) || isBlank(phone) || isBlank(password) || isBlank(confirmPassword)) {
            return "All fields are required.";
        }

        if (!email.contains("@") || !email.contains(".")) {
            return "Enter a valid email address.";
        }

        if (!phone.matches("\\d{10}")) {
            return "Phone number should be 10 digits.";
        }

        if (password.length() < 6) {
            return "Password must be at least 6 characters.";
        }

        if (!password.equals(confirmPassword)) {
            return "Password and Confirm Password do not match.";
        }

        Optional<User> existing = userDao.findByEmail(email);
        if (existing.isPresent()) {
            return "User already exists. Please login.";
        }

        boolean inserted = userDao.create(new User(fullName.trim(), email.trim().toLowerCase(), phone.trim(), password, "USER"));
        return inserted ? null : "Unable to register user right now.";
    }

    public User login(String email, String password) {
        if (isBlank(email) || isBlank(password)) {
            return null;
        }

        Optional<User> userOptional = userDao.findByEmail(email);
        if (userOptional.isEmpty()) {
            return null;
        }

        User user = userOptional.get();
        return user.getPassword().equals(password) ? user : null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
