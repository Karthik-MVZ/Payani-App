package com.payani.controller;

import com.payani.model.User;
import com.payani.service.AuthService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String query = req.getQueryString();
        resp.sendRedirect(req.getContextPath() + "/login.html" + (query == null ? "" : "?" + query));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        User user = authService.login(email, password);
        if (user == null) {
            String encodedError = URLEncoder.encode("Invalid email or password.", StandardCharsets.UTF_8);
            String encodedEmail = URLEncoder.encode(email == null ? "" : email, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/login.html?error=" + encodedError + "&email=" + encodedEmail);
            return;
        }

        req.getSession(true).setAttribute("user", user);
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/admin/bookings");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}
