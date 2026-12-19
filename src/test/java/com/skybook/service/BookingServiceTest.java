package com.skybook.service;

import com.skybook.entity.Booking;
import com.skybook.entity.Flight;
import com.skybook.entity.User;
import com.skybook.repository.BookingRepository;
import com.skybook.repository.FlightRepository;
import com.skybook.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;

    private User user;
    private Flight flight;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("user@test.com");

        flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("SB101");
        flight.setAvailableSeats(10);
        flight.setBasePrice(5000.0);
    }

    @Test
    void createBooking_decreasesSeatsAndSetsPendingStatus() {
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking booking = bookingService.createBooking("user@test.com", 1L, "Ivan Ivanov", "AN1234567");

        assertEquals("PENDING", booking.getStatus());
        assertEquals(5000.0, booking.getTotalPrice());
        assertEquals(9, flight.getAvailableSeats());
        assertEquals(1, booking.getPassengers().size());
        assertEquals("Ivan Ivanov", booking.getPassengers().get(0).getFullName());
    }

    @Test
    void createBooking_noSeats_throwsAndDoesNotSave() {
        flight.setAvailableSeats(0);
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

        assertThrows(RuntimeException.class,
                () -> bookingService.createBooking("user@test.com", 1L, "Ivan Ivanov", "AN1234567"));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void canCancel_withinTwentyFourHours_returnsTrue() {
        Booking booking = new Booking();
        booking.setStatus("PENDING");
        booking.setBookingDate(LocalDateTime.now().minusHours(2));

        assertTrue(bookingService.canCancel(booking));
    }

    @Test
    void canCancel_afterTwentyFourHours_returnsFalse() {
        Booking booking = new Booking();
        booking.setStatus("CONFIRMED");
        booking.setBookingDate(LocalDateTime.now().minusHours(25));

        assertFalse(bookingService.canCancel(booking));
    }

    @Test
    void canCancel_alreadyCancelled_returnsFalse() {
        Booking booking = new Booking();
        booking.setStatus("CANCELLED");
        booking.setBookingDate(LocalDateTime.now().minusHours(1));

        assertFalse(bookingService.canCancel(booking));
    }

    @Test
    void cancelBooking_setsCancelledAndReturnsSeat() {
        Booking booking = new Booking();
        booking.setId(7L);
        booking.setStatus("PENDING");
        booking.setBookingDate(LocalDateTime.now().minusHours(1));
        booking.setFlight(flight);

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUser(7L, user)).thenReturn(Optional.of(booking));

        bookingService.cancelBooking("user@test.com", 7L);

        assertEquals("CANCELLED", booking.getStatus());
        assertEquals(11, flight.getAvailableSeats());
    }

    @Test
    void cancelBooking_tooLate_throws() {
        Booking booking = new Booking();
        booking.setId(8L);
        booking.setStatus("CONFIRMED");
        booking.setBookingDate(LocalDateTime.now().minusDays(3));
        booking.setFlight(flight);

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUser(8L, user)).thenReturn(Optional.of(booking));

        assertThrows(RuntimeException.class, () -> bookingService.cancelBooking("user@test.com", 8L));
        assertEquals("CONFIRMED", booking.getStatus());
    }

    @Test
    void confirmPayment_pendingBecomesConfirmed() {
        Booking booking = new Booking();
        booking.setId(9L);
        booking.setStatus("PENDING");

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUser(9L, user)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking result = bookingService.confirmPayment("user@test.com", 9L);

        assertEquals("CONFIRMED", result.getStatus());
    }

    @Test
    void confirmPayment_notPending_doesNotChangeStatus() {
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setStatus("CANCELLED");

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(booking));

        Booking result = bookingService.confirmPayment("user@test.com", 10L);

        assertEquals("CANCELLED", result.getStatus());
        verify(bookingRepository, never()).save(any());
    }
}
