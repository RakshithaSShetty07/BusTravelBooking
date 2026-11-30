
package com.example.busbooking.entity;

import java.time.LocalDate;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(
    name = "bus_bookings",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"bus_number", "travel_date", "seat_number"}
        )
    }
)
public class BusBooking {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "bookingid")
	private Long bookingId;

    // Passenger Name Validation
    @NotBlank(message = "Passenger name is required")
    @Pattern(
        regexp = "^[\\p{L}][\\p{L} .'-]{1,99}$",
        message = "Enter a valid passenger name"
    )
    private String passengerName;

    // Indian Vehicle Registration Number Validation
    // Example: KA-19-AB-1234
    @NotBlank(message = "Bus number is required")
    @Pattern(
        regexp = "(?i)^[A-Z]{2}-(0[1-9]|[1-9][0-9])-[A-HJ-NP-Z]{1,3}-(?!0000)[0-9]{4}$",
        message = "Invalid vehicle number. Example: KA-19-AB-1234"
    )
    @Column(name = "bus_number")
    private String busNumber;

    // Source
    @NotBlank(message = "Source is required")
    private String source;

    // Destination
    @NotBlank(message = "Destination is required")
    private String destination;

    // Travel Date
    @NotNull(message = "Travel date is required")
    @FutureOrPresent(message = "Travel date cannot be in the past")
    @Column(name = "travel_date")
    private LocalDate travelDate;

    // Seat Number
    @NotNull(message = "Seat number is required")
    @Min(value = 1, message = "Seat number must be at least 1")
    @Max(value = 50, message = "Seat number cannot exceed 50")
    @Column(name = "seat_number")
    private Integer seatNumber;

    // Ticket Fare
    @NotNull(message = "Ticket fare is required")
    @DecimalMin(
        value = "0.01",
        message = "Fare must be greater than zero"
    )
    @Column(name = "ticket_fare")
    private Double ticketFare;

    // Default Constructor
    public BusBooking() {
    }

    // Getters and Setters

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public void setBusNumber(String busNumber) {
        this.busNumber = busNumber;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

    public Double getTicketFare() {
        return ticketFare;
    }

    public void setTicketFare(Double ticketFare) {
        this.ticketFare = ticketFare;
    }
}

