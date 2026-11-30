
package com.example.busbooking.service;

import java.time.LocalDate;
import java.util.List;

import com.example.busbooking.entity.BusBooking;

public interface BusBookingService {

    BusBooking createBooking(BusBooking booking);

    List<BusBooking> getAllBookings();

    BusBooking getBookingById(Long id);

    BusBooking updateBooking(Long id, BusBooking booking);

    void cancelBooking(Long id);

    List<BusBooking> searchByRoute(String source, String destination);

    List<BusBooking> searchByDate(LocalDate date);

    List<BusBooking> searchByPassenger(String name);
}
