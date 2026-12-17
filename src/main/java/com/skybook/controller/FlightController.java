package com.skybook.controller;

import com.skybook.entity.Flight;
import com.skybook.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    // Главная страница поиска
    @GetMapping("/search")
    public String searchPage() {
        return "flights/search-results";
    }

    // Страница результатов поиска
    @GetMapping("/results")
    public String searchResults(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String date,
            Model model) {

        List<Flight> flights;

        if (from != null && to != null) {
            flights = flightService.searchFlights(from, to, date);
        } else {
            flights = flightService.getAllFlights();
        }

        model.addAttribute("flights", flights);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("date", date);

        return "flights/search-results";
    }

    // Все рейсы
    @GetMapping
    public String allFlights(Model model) {
        model.addAttribute("flights", flightService.getAllFlights());
        return "flights/flights";
    }

    // Страница бронирования конкретного рейса
    @GetMapping("/{id}/book")
    public String bookFlight(@PathVariable Long id, Model model) {
        Flight flight = flightService.getFlightById(id);
        model.addAttribute("flight", flight);
        return "bookings/book-flight";
    }

    @GetMapping("/book")
    public String bookFlightByNumber(@RequestParam String flightNumber, Model model) {
        Flight flight = flightService.getFlightByFlightNumber(flightNumber);
        model.addAttribute("flight", flight);
        return "bookings/book-flight";
    }
}