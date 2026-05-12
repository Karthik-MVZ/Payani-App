(function () {
    var page = document.body ? document.body.getAttribute("data-page") : "";

    if (page === "login") {
        initLoginPage();
    }
    if (page === "splash") {
        initSplashPage();
    }
    if (page === "register") {
        initRegisterPage();
    }
    if (page === "dashboard") {
        initDashboardPage();
    }
    if (page === "admin") {
        initAdminPage();
    }

    function initLoginPage() {
        var params = new URLSearchParams(window.location.search);
        setInputValue("email", params.get("email"));
        showMessage("errorMessage", params.get("error"));
        showMessage("successMessage", params.get("success"));
    }

    function initSplashPage() {
        var letters = document.querySelectorAll(".splash-letter");
        letters.forEach(function (letter, index) {
            window.setTimeout(function () {
                letter.classList.add("reveal");
            }, 300 + (index * 260));
        });

        window.setTimeout(function () {
            window.location.href = "login";
        }, 3600);
    }

    function initRegisterPage() {
        var params = new URLSearchParams(window.location.search);
        setInputValue("fullName", params.get("fullName"));
        setInputValue("registerEmail", params.get("email"));
        setInputValue("phone", params.get("phone"));
        showMessage("errorMessage", params.get("error"));

        var registerForm = document.getElementById("registerForm");
        if (!registerForm) {
            return;
        }

        registerForm.addEventListener("submit", function (event) {
            var phone = registerForm.querySelector("input[name='phone']").value.trim();
            if (!/^\d{10}$/.test(phone)) {
                event.preventDefault();
                alert("Phone number must be exactly 10 digits.");
                return;
            }

            var password = registerForm.querySelector("input[name='password']").value;
            var confirm = registerForm.querySelector("input[name='confirmPassword']").value;
            if (password !== confirm) {
                event.preventDefault();
                alert("Password and Confirm Password must match.");
            }
        });
    }

    async function initDashboardPage() {
        var bookingForm = document.getElementById("bookingForm");
        if (bookingForm && bookingForm.dataset.bound !== "true") {
            bookingForm.addEventListener("submit", handleBookingSubmit);
            bookingForm.dataset.bound = "true";
        }

        var response = await fetch("api/dashboard", { credentials: "same-origin" });
        if (response.status === 401) {
            window.location.href = "login";
            return;
        }

        var data = await response.json();
        document.getElementById("welcomeName").textContent = data.user.fullName;
        showMessage("errorMessage", data.bookingError);
        showMessage("successMessage", data.bookingSuccess);
        renderBookings(data.bookings || []);
    }

    async function initAdminPage() {
        var response = await fetch("api/admin/bookings", { credentials: "same-origin" });
        if (response.status === 401) {
            window.location.href = "login";
            return;
        }

        var data = await response.json();
        showMessage("successMessage", data.adminMsg);
        renderAdminBookings(data.bookings || []);
    }

    async function handleBookingSubmit(event) {
        event.preventDefault();

        var form = event.currentTarget;
        var pickup = form.querySelector("input[name='pickup']").value.trim().toLowerCase();
        var drop = form.querySelector("input[name='dropPoint']").value.trim().toLowerCase();
        var distance = parseFloat(form.querySelector("input[name='distanceKm']").value || "0");

        if (pickup && drop && pickup === drop) {
            alert("Pickup and Drop locations must be different.");
            return;
        }

        if (!Number.isFinite(distance) || distance <= 0) {
            alert("Distance must be greater than zero.");
            return;
        }

        var body = new URLSearchParams(new FormData(form));
        var response = await fetch("bookings", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: body.toString(),
            credentials: "same-origin"
        });

        if (response.status === 401) {
            window.location.href = "login";
            return;
        }

        var data = await response.json();
        if (!response.ok) {
            showMessage("errorMessage", data.message || "Booking failed.");
            showMessage("successMessage", "");
            return;
        }

        showMessage("successMessage", data.message);
        showMessage("errorMessage", "");
        form.reset();
        await initDashboardPage();
    }

    function renderBookings(bookings) {
        var table = document.getElementById("bookingsTable");
        var body = document.getElementById("bookingsBody");
        var empty = document.getElementById("bookingEmpty");

        body.innerHTML = "";
        if (!bookings.length) {
            table.classList.add("hidden");
            empty.classList.remove("hidden");
            return;
        }

        empty.classList.add("hidden");
        table.classList.remove("hidden");

        bookings.forEach(function (booking) {
            var row = document.createElement("tr");
            row.innerHTML = ""
                + "<td>" + escapeHtml(booking.bookingId) + "</td>"
                + "<td>" + escapeHtml(booking.pickup) + " to " + escapeHtml(booking.dropPoint) + "</td>"
                + "<td>" + escapeHtml(booking.cabType) + "</td>"
                + "<td>" + escapeHtml(String(booking.distanceKm)) + " km</td>"
                + "<td>Rs. " + escapeHtml(String(booking.fareAmount)) + "</td>"
                + "<td>" + escapeHtml(booking.driverName || "Driver Pending") + "</td>"
                + "<td>" + escapeHtml(booking.tripTime) + "</td>"
                + "<td><span class=\"pill " + (booking.status === "CANCELLED" ? "cancelled" : "booked") + "\">"
                + escapeHtml(booking.status) + "</span></td>"
                + "<td></td>";

            if (booking.status !== "CANCELLED" && booking.status !== "COMPLETED") {
                var button = document.createElement("button");
                button.type = "button";
                button.className = "danger";
                button.textContent = "Cancel";
                button.addEventListener("click", function () {
                    cancelBooking(booking.bookingId);
                });
                row.lastChild.appendChild(button);
            }

            body.appendChild(row);
        });
    }

    async function cancelBooking(bookingId) {
        var response = await fetch("bookings", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: "action=cancel&bookingId=" + encodeURIComponent(bookingId),
            credentials: "same-origin"
        });

        if (response.status === 401) {
            window.location.href = "login";
            return;
        }

        var data = await response.json();
        if (!response.ok) {
            showMessage("errorMessage", data.message || "Unable to cancel booking.");
            return;
        }

        showMessage("successMessage", data.message);
        showMessage("errorMessage", "");
        await initDashboardPage();
    }

    function renderAdminBookings(bookings) {
        var table = document.getElementById("adminBookingsTable");
        var body = document.getElementById("adminBookingsBody");
        var empty = document.getElementById("bookingEmpty");

        body.innerHTML = "";
        if (!bookings.length) {
            table.classList.add("hidden");
            empty.classList.remove("hidden");
            return;
        }

        empty.classList.add("hidden");
        table.classList.remove("hidden");

        bookings.forEach(function (booking) {
            var row = document.createElement("tr");

            row.appendChild(createCell(booking.bookingId));
            row.appendChild(createCell(booking.userEmail));
            row.appendChild(createCell(booking.pickup + " to " + booking.dropPoint));
            row.appendChild(createCell(booking.cabType));
            row.appendChild(createCell("Rs. " + booking.fareAmount));
            row.appendChild(createCell(booking.tripTime));
            row.appendChild(createCell(booking.driverName || "Driver Pending"));
            row.appendChild(createCell(booking.status));

            var actionCell = document.createElement("td");
            var form = document.createElement("form");
            form.className = "admin-form";
            form.innerHTML = ""
                + "<select name='status' required>"
                + buildStatusOption("BOOKED", booking.status)
                + buildStatusOption("ASSIGNED", booking.status)
                + buildStatusOption("ON_TRIP", booking.status)
                + buildStatusOption("COMPLETED", booking.status)
                + buildStatusOption("CANCELLED", booking.status)
                + "</select>"
                + "<input type='text' name='driverName' placeholder='Driver name'>"
                + "<button type='submit'>Save</button>";

            form.querySelector("input[name='driverName']").value = booking.driverName || "";
            form.addEventListener("submit", function (event) {
                event.preventDefault();
                updateAdminBooking(booking.bookingId, new FormData(form));
            });

            actionCell.appendChild(form);
            row.appendChild(actionCell);
            body.appendChild(row);
        });
    }

    async function updateAdminBooking(bookingId, formData) {
        var body = new URLSearchParams();
        body.set("bookingId", bookingId);
        body.set("status", formData.get("status"));
        body.set("driverName", formData.get("driverName"));

        var response = await fetch("admin/bookings", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: body.toString(),
            credentials: "same-origin"
        });

        if (response.status === 401) {
            window.location.href = "login";
            return;
        }

        var data = await response.json();
        if (!response.ok) {
            showMessage("successMessage", data.message || "Update failed.");
            return;
        }

        showMessage("successMessage", data.message);
        await initAdminPage();
    }

    function buildStatusOption(value, current) {
        var selected = value === current ? " selected" : "";
        return "<option value='" + value + "'" + selected + ">" + value + "</option>";
    }

    function createCell(text) {
        var cell = document.createElement("td");
        cell.textContent = text || "";
        return cell;
    }

    function setInputValue(id, value) {
        var input = document.getElementById(id);
        if (input && value) {
            input.value = value;
        }
    }

    function showMessage(id, message) {
        var element = document.getElementById(id);
        if (!element) {
            return;
        }

        if (message) {
            element.textContent = message;
            element.classList.remove("hidden");
        } else {
            element.textContent = "";
            element.classList.add("hidden");
        }
    }

    function escapeHtml(value) {
        return String(value || "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/\"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }
})();
