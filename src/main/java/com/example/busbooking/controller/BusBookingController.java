
package com.example.busbooking.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.busbooking.entity.BusBooking;
import com.example.busbooking.service.BusBookingService;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class BusBookingController {

    private final BusBookingService service;

    public BusBookingController(BusBookingService service) {
        this.service = service;
    }

    @PostMapping("/bus-bookings")
    public ResponseEntity<BusBooking> createBooking(
            @Valid @RequestBody BusBooking booking) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createBooking(booking));
    }

    @GetMapping("/bus-bookings")
    public List<BusBooking> getAllBookings() {
        return service.getAllBookings();
    }

    @GetMapping("/bus-bookings/{id}")
    public BusBooking getBookingById(@PathVariable Long id) {
        return service.getBookingById(id);
    }

    @PutMapping("/bus-bookings/{id}")
    public BusBooking updateBooking(
            @PathVariable Long id,
            @Valid @RequestBody BusBooking booking) {

        return service.updateBooking(id, booking);
    }

    @DeleteMapping("/bus-bookings/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {

        service.cancelBooking(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bus-bookings/reports/route")
    public List<BusBooking> routeReport(
            @RequestParam String source,
            @RequestParam String dest) {

        return service.searchByRoute(source, dest);
    }

    @GetMapping("/bus-bookings/reports/date")
    public List<BusBooking> dateReport(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate travelDate) {

        return service.searchByDate(travelDate);
    }

    @GetMapping("/bus-bookings/reports/passenger")
    public List<BusBooking> passengerReport(
            @RequestParam String passengerName) {

        return service.searchByPassenger(passengerName);
    }

    @GetMapping("/buses")
    public List<Map<String, Object>> getBuses() {

        return List.of(
            Map.of(
                "busNumber", "KA-19-AB-1234",
                "source", "Moodbidri",
                "destination", "Mangalore",
                "busType", "Express",
                "fare", 60.0
            ),
            Map.of(
                "busNumber", "KA-19-CD-2345",
                "source", "Moodbidri",
                "destination", "Udupi",
                "busType", "Express",
                "fare", 80.0
            ),
            Map.of(
                "busNumber", "KA-20-EF-3456",
                "source", "Karkala",
                "destination", "Hebri",
                "busType", "Ordinary",
                "fare", 35.0
            ),
            Map.of(
                "busNumber", "KA-19-GH-4567",
                "source", "Bangalore",
                "destination", "Mangalore",
                "busType", "Sleeper",
                "fare", 500.0
            )
        );
    }

    @GetMapping("/buses/search")
    public List<Map<String, Object>> searchBuses(
            @RequestParam String source,
            @RequestParam String destination) {

        return getBuses().stream()
                .filter(bus ->
                    bus.get("source").toString()
                        .equalsIgnoreCase(source.trim())
                    &&
                    bus.get("destination").toString()
                        .equalsIgnoreCase(destination.trim())
                )
                .toList();
    }
}
