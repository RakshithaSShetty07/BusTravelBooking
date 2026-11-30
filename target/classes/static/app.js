
const API = "/api/v1/bus-bookings";

const $ = (id) => document.getElementById(id);

let toastInstance;

document.addEventListener("DOMContentLoaded", () => {

    // Dashboard page
    if ($("bookingRows")) {
        initializeDashboard();
    }

    // Add Booking page
    if ($("bookingForm")) {
        initializeBookingPage();
    }

});

function todayLocal() {
    const d = new Date();
    const offset = d.getTimezoneOffset();
    return new Date(d.getTime() - offset * 60000)
        .toISOString().slice(0, 10);
}

function showToast(message) {
    if (!$("appToast")) return;

    $("toastText").textContent = message;

    if (!toastInstance) {
        toastInstance = new bootstrap.Toast($("appToast"), {
            delay: 3000
        });
    }

    toastInstance.show();
}

async function request(url, options = {}) {

    const response = await fetch(url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        }
    });

    if (response.status === 204) return null;

    const text = await response.text();

    let data = null;

    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = text;
        }
    }

    if (!response.ok) {
        const message = data && typeof data === "object"
            ? Object.values(data).join(" | ")
            : (data || `Request failed (${response.status})`);

        throw new Error(message);
    }

    return data;
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, ch => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    }[ch]));
}


// ===============================
// DASHBOARD
// ===============================

function initializeDashboard() {

    $("newBookingBtn").addEventListener("click", () => {
        window.location.href = "add-booking.html";
    });

    $("refreshBtn").addEventListener("click", loadBookings);

    $("allReportBtn").addEventListener("click", loadBookings);

    $("routeReportBtn").addEventListener("click", searchRoute);

    $("dateReportBtn").addEventListener("click", searchDate);

    $("passengerReportBtn").addEventListener("click", searchPassenger);

    $("bookingRows").addEventListener("click", event => {

        const button = event.target.closest("button");

        if (!button) return;

        const id = button.dataset.id;

        if (button.dataset.action === "edit") {
            editBooking(id);
        }

        if (button.dataset.action === "delete") {
            cancelBooking(id);
        }

    });

    $("selectAll").addEventListener("change", event => {
        document.querySelectorAll(".booking-checkbox")
            .forEach(checkbox => {
                checkbox.checked = event.target.checked;
            });
    });

    $("deleteSelectedBtn").addEventListener("click", deleteSelected);

    $("reportDate").value = todayLocal();

    loadBookings();

    const message = sessionStorage.getItem("bookingMessage");

    if (message) {
        showToast(message);
        sessionStorage.removeItem("bookingMessage");
    }
}


async function loadBookings() {

    try {
        const data = await request(API);

        renderBookings(data);

        $("reportMessage").textContent = "Showing all bookings.";

    } catch (error) {

        $("bookingRows").innerHTML = `
            <tr>
                <td colspan="9" class="text-center text-danger py-4">
                    ${escapeHtml(error.message)}
                </td>
            </tr>`;

    }
}


function renderBookings(bookings) {

    $("selectAll").checked = false;

    if (!Array.isArray(bookings) || bookings.length === 0) {

        $("bookingRows").innerHTML = `
            <tr>
                <td colspan="9" class="text-center text-secondary py-4">
                    No bookings found.
                </td>
            </tr>`;

        $("recordCount").textContent = "0 bookings";

        return;
    }

    $("bookingRows").innerHTML = bookings.map(b => `

        <tr>
            <td>
                <input type="checkbox"
                       class="booking-checkbox"
                       value="${b.bookingId}">
            </td>

            <td>${b.bookingId}</td>

            <td>${escapeHtml(b.passengerName)}</td>

            <td>${escapeHtml(b.busNumber)}</td>

            <td class="route-text">
                ${escapeHtml(b.source)} → ${escapeHtml(b.destination)}
            </td>

            <td>${escapeHtml(b.travelDate)}</td>

            <td>${b.seatNumber}</td>

            <td>₹${Number(b.ticketFare).toFixed(2)}</td>

            <td class="text-nowrap">

                <button class="btn btn-sm btn-outline-primary action-btn"
                        data-action="edit"
                        data-id="${b.bookingId}">
                    Edit
                </button>

                <button class="btn btn-sm btn-outline-danger action-btn"
                        data-action="delete"
                        data-id="${b.bookingId}">
                    Delete
                </button>

            </td>
        </tr>

    `).join("");

    $("recordCount").textContent =
        `${bookings.length} booking(s)`;
}


function editBooking(id) {

    window.location.href =
        `add-booking.html?id=${encodeURIComponent(id)}`;

}


async function cancelBooking(id) {

    if (!confirm(`Are you sure you want to delete booking #${id}?`)) {
        return;
    }

    try {

        await request(`${API}/${id}`, {
            method: "DELETE"
        });

        showToast("Booking deleted successfully.");

        await loadBookings();

    } catch (error) {

        showToast(error.message);

    }
}


async function deleteSelected() {

    const selected = [
        ...document.querySelectorAll(".booking-checkbox:checked")
    ].map(checkbox => checkbox.value);

    if (selected.length === 0) {
        showToast("Please select at least one booking.");
        return;
    }

    if (!confirm(`Delete ${selected.length} selected booking(s)?`)) {
        return;
    }

    try {

        for (const id of selected) {
            await request(`${API}/${id}`, {
                method: "DELETE"
            });
        }

        showToast("Selected bookings deleted successfully.");

        await loadBookings();

    } catch (error) {

        showToast(error.message);

    }
}


// ===============================
// REPORTS
// ===============================

async function displayReport(url, label) {

    try {

        const data = await request(url);

        renderBookings(data);

        $("reportMessage").textContent =
            `${label}: ${data.length} booking(s) found.`;

    } catch (error) {

        $("reportMessage").textContent = error.message;

        showToast(error.message);

    }
}


function searchRoute() {

    const source = $("reportSource").value.trim();

    const dest = $("reportDest").value.trim();

    if (!source || !dest) {
        showToast("Enter both source and destination.");
        return;
    }

    const params = new URLSearchParams({
        source,
        dest
    });

    displayReport(
        `${API}/reports/route?${params.toString()}`,
        `Route ${source} to ${dest}`
    );

}


function searchDate() {

    const travelDate = $("reportDate").value;

    if (!travelDate) {
        showToast("Select a travel date.");
        return;
    }

    const params = new URLSearchParams({
        travelDate
    });

    displayReport(
        `${API}/reports/date?${params.toString()}`,
        `Travel date ${travelDate}`
    );

}


function searchPassenger() {

    const passengerName = $("reportPassenger").value.trim();

    if (!passengerName) {
        showToast("Enter a passenger name.");
        return;
    }

    const params = new URLSearchParams({
        passengerName
    });

    displayReport(
        `${API}/reports/passenger?${params.toString()}`,
        `Passenger ${passengerName}`
    );

}


// ===============================
// ADD / EDIT BOOKING PAGE
// ===============================

function initializeBookingPage() {

    const form = $("bookingForm");

    $("travelDate").min = todayLocal();

    $("resetBtn").addEventListener("click", resetForm);

    form.addEventListener("submit", saveBooking);

    const params = new URLSearchParams(window.location.search);

    const id = params.get("id");

    if (id) {
        loadBookingForEdit(id);
    }

}


function showFormMessage(message, isError = true) {

    $("formMessage").className = isError
        ? "mt-3 text-danger small"
        : "mt-3 text-success small";

    $("formMessage").textContent = message;

}


function formData() {

    return {

        passengerName: $("passengerName").value.trim(),

        busNumber: $("busNumber").value.trim().toUpperCase(),

        source: $("source").value.trim(),

        destination: $("destination").value.trim(),

        travelDate: $("travelDate").value,

        seatNumber: Number($("seatNumber").value),

        ticketFare: Number($("ticketFare").value)

    };

}


async function loadBookingForEdit(id) {

    try {

        const b = await request(`${API}/${id}`);

        $("bookingId").value = b.bookingId;

        $("passengerName").value = b.passengerName;

        $("busNumber").value = b.busNumber;

        $("source").value = b.source;

        $("destination").value = b.destination;

        $("travelDate").value = b.travelDate;

        $("seatNumber").value = b.seatNumber;

        $("ticketFare").value = b.ticketFare;

        $("formTitle").textContent = `Edit Booking #${id}`;

        $("saveBtn").textContent = "Update Booking";

        showFormMessage(
            "Edit the details and click Update Booking.",
            false
        );

    } catch (error) {

        showFormMessage(error.message);

    }

}


async function saveBooking(event) {

    event.preventDefault();

    const id = $("bookingId").value;

    const booking = formData();

    if (booking.source.toLowerCase() ===
        booking.destination.toLowerCase()) {

        showFormMessage(
            "Source and destination must be different."
        );

        return;
    }

    if (booking.seatNumber < 1 || booking.seatNumber > 50) {

        showFormMessage(
            "Seat number must be between 1 and 50."
        );

        return;
    }

    if (booking.travelDate < todayLocal()) {

        showFormMessage(
            "Travel date must be today or a future date."
        );

        return;
    }

    try {

        await request(id ? `${API}/${id}` : API, {

            method: id ? "PUT" : "POST",

            body: JSON.stringify(booking)

        });

        sessionStorage.setItem(
            "bookingMessage",
            id
                ? "Booking updated successfully."
                : "Booking saved successfully."
        );

        window.location.href = "index.html";

    } catch (error) {

        showFormMessage(error.message);

    }

}


function resetForm() {

    $("bookingForm").reset();

    $("bookingId").value = "";

    $("formTitle").textContent = "Add New Booking";

    $("saveBtn").textContent = "Save Booking";

    $("travelDate").min = todayLocal();

    $("formMessage").textContent = "";

    const params = new URLSearchParams(window.location.search);

    if (params.has("id")) {
        window.location.href = "add-booking.html";
    }

}
