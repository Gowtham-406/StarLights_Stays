
package com.starlight.bookingservice.repository;

import com.starlight.bookingservice.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find all bookings belonging to a particular user
    List<Booking> findByUserEmail(String userEmail);

    // Check whether a room is already booked for overlapping dates
    boolean existsByRoomIdAndStatusNotAndCheckInDateLessThanAndCheckOutDateGreaterThan(
            Long roomId,
            String status,
            LocalDate checkOutDate,
            LocalDate checkInDate
    );

    // Check overlapping bookings during an update, excluding the current booking
    boolean existsByRoomIdAndStatusNotAndCheckInDateLessThanAndCheckOutDateGreaterThanAndIdNot(
            Long roomId,
            String status,
            LocalDate checkOutDate,
            LocalDate checkInDate,
            Long id
    );
}