
package com.starlight.bookingservice.controller;

import com.starlight.bookingservice.entity.Booking;
import com.starlight.bookingservice.repository.BookingRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingRepository bookingRepository;

    public BookingController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    // 1. Create a booking
    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestBody Booking booking,
            Principal principal) {

        // Validate dates
        if (booking.getCheckInDate() == null ||
                booking.getCheckOutDate() == null) {

            return ResponseEntity.badRequest()
                    .body("Check-in and check-out dates are required");
        }

        if (!booking.getCheckOutDate()
                .isAfter(booking.getCheckInDate())) {

            return ResponseEntity.badRequest()
                    .body("Check-out date must be after check-in date");
        }

        if (booking.getCheckInDate().isBefore(LocalDate.now())) {

            return ResponseEntity.badRequest()
                    .body("Check-in date cannot be in the past");
        }

        // Validate number of guests
        if (booking.getNumberOfGuests() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Number of guests must be greater than zero");
        }

        // Validate room ID
        if (booking.getRoomId() == null || booking.getRoomId() <= 0) {

            return ResponseEntity.badRequest()
                    .body("A valid room ID is required");
        }

        // Check room availability
        boolean roomAlreadyBooked =
                bookingRepository
                        .existsByRoomIdAndStatusNotAndCheckInDateLessThanAndCheckOutDateGreaterThan(
                                booking.getRoomId(),
                                "CANCELLED",
                                booking.getCheckOutDate(),
                                booking.getCheckInDate()
                        );

        if (roomAlreadyBooked) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Room is already booked for the selected dates");
        }

        // Get the authenticated user's email from the JWT
        booking.setUserEmail(principal.getName());

        // Set the initial status
        booking.setStatus("CONFIRMED");

        Booking savedBooking = bookingRepository.save(booking);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedBooking);
    }

    // 2. Get bookings belonging to the logged-in user
    @GetMapping
    public ResponseEntity<List<Booking>> getMyBookings(
            Principal principal) {

        List<Booking> bookings =
                bookingRepository.findByUserEmail(principal.getName());

        return ResponseEntity.ok(bookings);
    }

    // 3. Get a specific booking
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(
            @PathVariable Long id,
            Principal principal) {

        Booking booking = bookingRepository.findById(id)
                .orElse(null);

        if (booking == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Booking not found");
        }

        if (!booking.getUserEmail().equals(principal.getName())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot access another user's booking");
        }

        return ResponseEntity.ok(booking);
    }

    // 4. Update a booking
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBooking(
            @PathVariable Long id,
            @RequestBody Booking updatedBooking,
            Principal principal) {

        Booking existingBooking = bookingRepository.findById(id)
                .orElse(null);

        if (existingBooking == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Booking not found");
        }

        // Check ownership
        if (!existingBooking.getUserEmail()
                .equals(principal.getName())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot update another user's booking");
        }

        // Validate dates
        if (updatedBooking.getCheckInDate() == null ||
                updatedBooking.getCheckOutDate() == null) {

            return ResponseEntity.badRequest()
                    .body("Check-in and check-out dates are required");
        }

        if (!updatedBooking.getCheckOutDate()
                .isAfter(updatedBooking.getCheckInDate())) {

            return ResponseEntity.badRequest()
                    .body("Check-out date must be after check-in date");
        }

        if (updatedBooking.getCheckInDate()
                .isBefore(LocalDate.now())) {

            return ResponseEntity.badRequest()
                    .body("Check-in date cannot be in the past");
        }

        if (updatedBooking.getNumberOfGuests() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Number of guests must be greater than zero");
        }

        if (updatedBooking.getRoomId() == null ||
                updatedBooking.getRoomId() <= 0) {

            return ResponseEntity.badRequest()
                    .body("A valid room ID is required");
        }

        // Check availability, excluding this booking itself
        boolean roomAlreadyBooked =
                bookingRepository
                        .existsByRoomIdAndStatusNotAndCheckInDateLessThanAndCheckOutDateGreaterThanAndIdNot(
                                updatedBooking.getRoomId(),
                                "CANCELLED",
                                updatedBooking.getCheckOutDate(),
                                updatedBooking.getCheckInDate(),
                                id
                        );

        if (roomAlreadyBooked) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Room is already booked for the selected dates");
        }

        // Update permitted fields only
        existingBooking.setRoomId(updatedBooking.getRoomId());
        existingBooking.setCheckInDate(updatedBooking.getCheckInDate());
        existingBooking.setCheckOutDate(updatedBooking.getCheckOutDate());
        existingBooking.setNumberOfGuests(
                updatedBooking.getNumberOfGuests());

        // Preserve the existing owner and booking status
        Booking savedBooking = bookingRepository.save(existingBooking);

        return ResponseEntity.ok(savedBooking);
    }

    // 5. Delete a booking
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(
            @PathVariable Long id,
            Principal principal) {

        Booking booking = bookingRepository.findById(id)
                .orElse(null);

        if (booking == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Booking not found");
        }

        if (!booking.getUserEmail().equals(principal.getName())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot delete another user's booking");
        }

        bookingRepository.delete(booking);

        return ResponseEntity.ok("Booking deleted successfully");
    }
}
