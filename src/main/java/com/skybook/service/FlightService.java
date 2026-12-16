package com.skybook.service;

import com.skybook.entity.Flight;
import com.skybook.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public List<Flight> searchFlights(String from, String to, String date) {
        return searchFlightsAdvanced(from, to, null, date);
    }

    public List<Flight> searchFlightsAdvanced(String from, String to, String airline, String date) {
        LocalDateTime start = LocalDateTime.of(1970, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2100, 1, 1, 0, 0);

        if (date != null && !date.isBlank()) {
            LocalDate searchDate = LocalDate.parse(date, dateFormatter);
            start = searchDate.atStartOfDay();
            end = searchDate.plusDays(1).atStartOfDay();
        }

        return flightRepository.searchFlightsAdvanced(from, to, airline, start, end);
    }

    public Flight getFlightById(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
    }

    public Flight getFlightByFlightNumber(String flightNumber) {
        return flightRepository.findByFlightNumberIgnoreCase(flightNumber)
                .orElseThrow(() -> new RuntimeException("Flight not found with flightNumber: " + flightNumber));
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public Flight createFlight(Flight flight) {
        // Устанавливаем доступные места
        if (flight.getAvailableSeats() == null) {
            flight.setAvailableSeats(flight.getTotalSeats());
        }
        return flightRepository.save(flight);
    }

    public void deleteFlight(Long id) {
        if (!flightRepository.existsById(id)) {
            throw new RuntimeException("Flight not found with id: " + id);
        }
        flightRepository.deleteById(id);
    }

    public Flight updateFlight(Long id, Flight updatedFlight) {
        Flight existingFlight = getFlightById(id);

        existingFlight.setFlightNumber(updatedFlight.getFlightNumber());
        existingFlight.setAirline(updatedFlight.getAirline());
        existingFlight.setDepartureAirport(updatedFlight.getDepartureAirport());
        existingFlight.setArrivalAirport(updatedFlight.getArrivalAirport());
        existingFlight.setDepartureTime(updatedFlight.getDepartureTime());
        existingFlight.setArrivalTime(updatedFlight.getArrivalTime());
        existingFlight.setAircraftModel(updatedFlight.getAircraftModel());
        existingFlight.setTotalSeats(updatedFlight.getTotalSeats());
        existingFlight.setBasePrice(updatedFlight.getBasePrice());

        return flightRepository.save(existingFlight);
    }
}