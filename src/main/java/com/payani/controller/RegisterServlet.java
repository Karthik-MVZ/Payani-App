package com.payani.controller;

import com.payani.service.AuthService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String query = req.getQueryString();
        resp.sendRedirect(req.getContextPath() + "/register.html" + (query == null ? "" : "?" + query));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        String validationError = authService.register(fullName, email, phone, password, confirmPassword);
        if (validationError != null) {
            String redirect = req.getContextPath() + "/register.html?error=" + encode(validationError)
                    + "&fullName=" + encode(fullName)
                    + "&email=" + encode(email)
                    + "&phone=" + encode(phone);
            resp.sendRedirect(redirect);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/login.html?success=" + encode("Registration successful. Please login."));
    }

    private String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
