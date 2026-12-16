package com.skybook.service;

import com.skybook.entity.Booking;
import com.skybook.entity.Flight;
import com.skybook.entity.Passenger;
import com.skybook.entity.User;
import com.skybook.repository.BookingRepository;
import com.skybook.repository.FlightRepository;
import com.skybook.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;

    @Transactional
    public Booking createBooking(String userEmail, Long flightId, String passengerName, String passportNumber) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + flightId));

        if (flight.getAvailableSeats() == null || flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No available seats for flight: " + flight.getFlightNumber());
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setFlight(flight);
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus("PENDING");
        booking.setTotalPrice(flight.getBasePrice());

        Passenger passenger = new Passenger();
        passenger.setFullName(passengerName);
        passenger.setPassportNumber(passportNumber);
        passenger.setBooking(booking);

        List<Passenger> passengers = new ArrayList<>();
        passengers.add(passenger);
        booking.setPassengers(passengers);

        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookingsForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

        return bookingRepository.findByUserOrderByBookingDateDesc(user);
    }

    @Transactional(readOnly = true)
    public Booking getBookingForUser(String userEmail, Long bookingId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

        return bookingRepository.findByIdAndUser(bookingId, user)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));
    }

    @Transactional
    public void cancelBooking(String userEmail, Long bookingId) {
        Booking booking = getBookingForUser(userEmail, bookingId);

        if (!canCancel(booking)) {
            throw new RuntimeException("Booking cannot be cancelled");
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            return;
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        Flight flight = booking.getFlight();
        if (flight.getAvailableSeats() == null) {
            flight.setAvailableSeats(0);
        }
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);
    }

    @Transactional(readOnly = true)
    public boolean canCancel(Booking booking) {
        if (booking.getBookingDate() == null) {
            return false;
        }
        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            return false;
        }
        return booking.getBookingDate().plusHours(24).isAfter(LocalDateTime.now());
    }

    @Transactional
    public Booking confirmPayment(String userEmail, Long bookingId) {
        Booking booking = getBookingForUser(userEmail, bookingId);

        if (!"PENDING".equalsIgnoreCase(booking.getStatus())) {
            return booking;
        }

        booking.setStatus("CONFIRMED");
        return bookingRepository.save(booking);
    }
}
