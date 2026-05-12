package com.payani.controller;

import com.payani.service.BookingService;
import com.payani.util.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "AdminBookingServlet", urlPatterns = {"/admin/bookings"})
public class AdminBookingServlet extends HttpServlet {

    private final BookingService bookingService = new BookingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/admin-bookings.html");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String bookingId = req.getParameter("bookingId");
        String status = req.getParameter("status");
        String driverName = req.getParameter("driverName");

        boolean updated = bookingService.adminUpdateBooking(bookingId, status, driverName);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        if (updated) {
            resp.getWriter().write("{\"success\":true,\"message\":\"Booking updated.\"}");
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"success\":false,\"message\":\"Failed to update booking.\"}");
        }
    }
}
