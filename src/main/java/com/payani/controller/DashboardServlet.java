package com.payani.controller;

import com.payani.model.User;
import com.payani.service.BookingService;
import com.payani.util.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!SessionUtil.isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/admin/bookings");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/dashboard.html");
    }
}
