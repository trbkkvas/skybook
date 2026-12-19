package com.skybook.service;

import com.skybook.entity.Booking;
import com.skybook.entity.Flight;
import com.skybook.entity.Passenger;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class EmailServiceTest {

    @Test
    void buildTicketText_containsFlightPassengerAndPrice() {
        Flight flight = new Flight();
        flight.setFlightNumber("SB101");
        flight.setAirline("SkyBook");
        flight.setDepartureAirport("Бишкек");
        flight.setArrivalAirport("Стамбул");
        flight.setDepartureTime(LocalDateTime.of(2026, 1, 15, 10, 30));
        flight.setArrivalTime(LocalDateTime.of(2026, 1, 15, 15, 0));

        Passenger passenger = new Passenger();
        passenger.setFullName("Ivan Ivanov");
        passenger.setPassportNumber("AN1234567");

        Booking booking = new Booking();
        booking.setId(42L);
        booking.setStatus("CONFIRMED");
        booking.setTotalPrice(5000.0);
        booking.setFlight(flight);
        booking.setPassengers(List.of(passenger));

        EmailService emailService = new EmailService(mock(JavaMailSender.class));
        String text = emailService.buildTicketText(booking);

        assertTrue(text.contains("#42"));
        assertTrue(text.contains("SB101"));
        assertTrue(text.contains("Бишкек -> Стамбул"));
        assertTrue(text.contains("15.01.2026 10:30"));
        assertTrue(text.contains("Ivan Ivanov"));
        assertTrue(text.contains("AN1234567"));
        assertTrue(text.contains("5000.0"));
    }
}
