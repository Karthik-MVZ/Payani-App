package com.payani.controller;

import com.payani.model.User;
import com.payani.service.BookingService;
import com.payani.util.JsonUtil;
import com.payani.util.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "BookingServlet", urlPatterns = {"/bookings"})
public class BookingServlet extends HttpServlet {

    private final BookingService bookingService = new BookingService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!SessionUtil.isLoggedIn(req)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        User user = SessionUtil.currentUser(req);
        String action = req.getParameter("action");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        if ("cancel".equalsIgnoreCase(action)) {
            String bookingId = req.getParameter("bookingId");
            boolean cancelled = bookingService.cancelBooking(bookingId, user.getEmail());
            if (cancelled) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Booking cancelled successfully.\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"success\":false,\"message\":\"Unable to cancel booking.\"}");
            }
            return;
        }

        String pickup = req.getParameter("pickup");
        String dropPoint = req.getParameter("dropPoint");
        String cabType = req.getParameter("cabType");
        String tripTime = req.getParameter("tripTime");
        String distanceKm = req.getParameter("distanceKm");

        String error = bookingService.createBooking(user.getEmail(), pickup, dropPoint, cabType, tripTime, distanceKm);
        if (error == null) {
            resp.getWriter().write("{\"success\":true,\"message\":\"Booking placed successfully.\"}");
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"success\":false,\"message\":" + JsonUtil.quote(error) + "}");
        }
    }
}
