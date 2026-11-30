
package com.example.busbooking.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.busbooking.entity.BusBooking;

@Repository
public interface BusRepository extends JpaRepository<BusBooking, Long> {

    boolean existsByBusNumberAndTravelDateAndSeatNumber(
        String busNumber,
        LocalDate travelDate,
        Integer seatNumber
    );

    List<BusBooking> findBySourceIgnoreCaseAndDestinationIgnoreCase(
        String source,
        String destination
    );

    List<BusBooking> findByTravelDate(LocalDate travelDate);

    List<BusBooking> findByPassengerNameContainingIgnoreCase(
        String passengerName
    );
}
