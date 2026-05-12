package com.payani.controller;

import com.payani.model.RideBooking;
import com.payani.model.User;
import com.payani.service.BookingService;
import com.payani.util.JsonUtil;
import com.payani.util.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet(name = "DashboardDataServlet", urlPatterns = {"/api/dashboard"})
public class DashboardDataServlet extends HttpServlet {

    private final BookingService bookingService = new BookingService();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!SessionUtil.isLoggedIn(req)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        User user = SessionUtil.currentUser(req);
        List<RideBooking> bookings = bookingService.userBookings(user.getEmail());

        String bookingError = takeSessionMessage(req, "bookingError");
        String bookingSuccess = takeSessionMessage(req, "bookingSuccess");

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"user\":{")
                .append("\"fullName\":").append(JsonUtil.quote(user.getFullName())).append(",")
                .append("\"email\":").append(JsonUtil.quote(user.getEmail())).append(",")
                .append("\"role\":").append(JsonUtil.quote(user.getRole()))
                .append("},");
        json.append("\"bookingError\":").append(JsonUtil.quote(bookingError)).append(",");
        json.append("\"bookingSuccess\":").append(JsonUtil.quote(bookingSuccess)).append(",");
        json.append("\"bookings\":[");

        for (int i = 0; i < bookings.size(); i++) {
            RideBooking booking = bookings.get(i);
            if (i > 0) {
                json.append(",");
            }
            json.append("{")
                    .append("\"bookingId\":").append(JsonUtil.quote(booking.getBookingId())).append(",")
                    .append("\"pickup\":").append(JsonUtil.quote(booking.getPickup())).append(",")
                    .append("\"dropPoint\":").append(JsonUtil.quote(booking.getDropPoint())).append(",")
                    .append("\"cabType\":").append(JsonUtil.quote(booking.getCabType())).append(",")
                    .append("\"distanceKm\":").append(booking.getDistanceKm()).append(",")
                    .append("\"fareAmount\":").append(booking.getFareAmount()).append(",")
                    .append("\"driverName\":").append(JsonUtil.quote(booking.getDriverName())).append(",")
                    .append("\"status\":").append(JsonUtil.quote(booking.getStatus())).append(",")
                    .append("\"tripTime\":").append(JsonUtil.quote(booking.getTripTime().format(FORMATTER)))
                    .append("}");
        }

        json.append("]}");

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(json.toString());
    }

    private String takeSessionMessage(HttpServletRequest req, String key) {
        Object value = req.getSession().getAttribute(key);
        if (value != null) {
            req.getSession().removeAttribute(key);
            return value.toString();
        }
        return null;
    }
}
