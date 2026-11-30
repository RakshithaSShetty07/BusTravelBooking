
package com.example.busbooking.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.busbooking.entity.BusBooking;
import com.example.busbooking.exception.ResourceNotFoundException;
import com.example.busbooking.repository.BusRepository;

@Service
@Transactional
public class BusBookingServiceImpl implements BusBookingService {

    private final BusRepository repository;

    public BusBookingServiceImpl(BusRepository repository) {
        this.repository = repository;
    }

    @Override
    public BusBooking createBooking(BusBooking booking) {

        validateBooking(booking);

        if (repository.existsByBusNumberAndTravelDateAndSeatNumber(
                booking.getBusNumber(),
                booking.getTravelDate(),
                booking.getSeatNumber())) {

            throw new IllegalArgumentException(
                "This seat is already booked for this bus and date."
            );
        }

        return repository.save(booking);
    }

    @Override
    public List<BusBooking> getAllBookings() {
        return repository.findAll();
    }

    @Override
    public BusBooking getBookingById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Booking not found with ID: " + id
                )
            );
    }

    @Override
    public BusBooking updateBooking(Long id, BusBooking updated) {

        BusBooking existing = getBookingById(id);

        validateBooking(updated);

        boolean seatTaken =
            repository.existsByBusNumberAndTravelDateAndSeatNumber(
                updated.getBusNumber(),
                updated.getTravelDate(),
                updated.getSeatNumber()
            );

        boolean sameSeat =
            existing.getBusNumber().equalsIgnoreCase(updated.getBusNumber())
            && existing.getTravelDate().equals(updated.getTravelDate())
            && existing.getSeatNumber().equals(updated.getSeatNumber());

        if (seatTaken && !sameSeat) {
            throw new IllegalArgumentException(
                "This seat is already booked."
            );
        }

        existing.setPassengerName(updated.getPassengerName().trim());
        existing.setBusNumber(updated.getBusNumber().trim().toUpperCase());
        existing.setSource(updated.getSource().trim());
        existing.setDestination(updated.getDestination().trim());
        existing.setTravelDate(updated.getTravelDate());
        existing.setSeatNumber(updated.getSeatNumber());
        existing.setTicketFare(updated.getTicketFare());

        return repository.save(existing);
    }

    @Override
    public void cancelBooking(Long id) {
        BusBooking booking = getBookingById(id);
        repository.delete(booking);
    }

    @Override
    public List<BusBooking> searchByRoute(
            String source, String destination) {
        return repository.findBySourceIgnoreCaseAndDestinationIgnoreCase(
            source, destination
        );
    }

    @Override
    public List<BusBooking> searchByDate(LocalDate date) {
        return repository.findByTravelDate(date);
    }

    @Override
    public List<BusBooking> searchByPassenger(String name) {
        return repository.findByPassengerNameContainingIgnoreCase(name);
    }

    private void validateBooking(BusBooking booking) {

        if (booking.getPassengerName() == null ||
            !booking.getPassengerName().trim()
                .matches("^[\\p{L}][\\p{L} .'-]{1,99}$")) {
            throw new IllegalArgumentException(
                "Enter a valid passenger name."
            );
        }

        if (booking.getBusNumber() == null ||
            !booking.getBusNumber().trim().toUpperCase()
                .matches("^[A-Z]{2}-[0-9]{2}-[A-Z]{1,3}-[0-9]{1,4}$")) {
            throw new IllegalArgumentException(
                "Invalid vehicle number. Example: KA-19-AB-1234"
            );
        }

        if (booking.getSource() == null ||
            booking.getSource().isBlank() ||
            booking.getDestination() == null ||
            booking.getDestination().isBlank()) {
            throw new IllegalArgumentException(
                "Source and destination are required."
            );
        }

        if (booking.getSource().trim()
                .equalsIgnoreCase(booking.getDestination().trim())) {
            throw new IllegalArgumentException(
                "Source and destination must be different."
            );
        }

        if (booking.getTravelDate() == null ||
            booking.getTravelDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Choose a valid travel date."
            );
        }

        if (booking.getSeatNumber() == null ||
            booking.getSeatNumber() < 1 ||
            booking.getSeatNumber() > 50) {
            throw new IllegalArgumentException(
                "Seat number must be between 1 and 50."
            );
        }

        if (booking.getTicketFare() == null ||
            booking.getTicketFare() <= 0) {
            throw new IllegalArgumentException(
                "Ticket fare must be greater than zero."
            );
        }

        booking.setPassengerName(booking.getPassengerName().trim());
        booking.setBusNumber(booking.getBusNumber().trim().toUpperCase());
        booking.setSource(booking.getSource().trim());
        booking.setDestination(booking.getDestination().trim());
    }
}
