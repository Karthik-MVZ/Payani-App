package com.payani.model;

public class User {

    private final String fullName;
    private final String email;
    private final String phone;
    private final String password;
    private final String role;

    public User(String fullName, String email, String phone, String password) {
        this(fullName, email, phone, password, "USER");
    }

    public User(String fullName, String email, String phone, String password, String role) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}
