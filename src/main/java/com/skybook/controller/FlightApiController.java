package com.skybook.controller;

import com.skybook.entity.Flight;
import com.skybook.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
public class FlightApiController {

    private final FlightService flightService;

    @GetMapping("/search")
    public List<Flight> search(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String airline,
            @RequestParam(required = false) String date
    ) {
        boolean hasAnyFilter =
                (from != null && !from.isBlank())
                        || (to != null && !to.isBlank())
                        || (airline != null && !airline.isBlank())
                        || (date != null && !date.isBlank());

        if (hasAnyFilter) {
            return flightService.searchFlightsAdvanced(from, to, airline, date);
        }
        return flightService.getAllFlights();
    }
}
