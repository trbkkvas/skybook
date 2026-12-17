package com.skybook.controller;

import com.skybook.entity.Flight;
import com.skybook.entity.FlightSegment;
import com.skybook.repository.AircraftRepository;
import com.skybook.repository.FlightRepository;
import com.skybook.repository.FlightSegmentRepository;
import com.skybook.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/manager/flights")
@PreAuthorize("hasRole('CONTENT_MANAGER')")
@RequiredArgsConstructor
public class ManagerFlightController {

    private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;
    private final FlightSegmentRepository flightSegmentRepository;
    private final FileStorageService fileStorageService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("flights", flightRepository.findAll());
        return "manager/flights";
    }

    @GetMapping("/{id}/segments")
    public String segments(@PathVariable Long id, Model model) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        model.addAttribute("flight", flight);
        model.addAttribute("segments", flightSegmentRepository.findByFlightOrderBySequenceAsc(flight));
        return "manager/segments";
    }

    @GetMapping("/{id}/segments/new")
    public String createSegmentForm(@PathVariable Long id, Model model) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        FlightSegment s = new FlightSegment();
        s.setSequence(1);
        model.addAttribute("flight", flight);
        model.addAttribute("segment", s);
        return "manager/segment-form";
    }

    @PostMapping("/{id}/segments")
    public String createSegment(@PathVariable Long id, @ModelAttribute FlightSegment segment) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        segment.setFlight(flight);
        flightSegmentRepository.save(segment);
        syncFlightFromSegments(flight);
        return "redirect:/manager/flights/" + id + "/segments";
    }

    @GetMapping("/{id}/segments/{segmentId}/edit")
    public String editSegmentForm(@PathVariable Long id, @PathVariable Long segmentId, Model model) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        FlightSegment segment = flightSegmentRepository.findById(segmentId)
                .orElseThrow(() -> new RuntimeException("Segment not found"));

        model.addAttribute("flight", flight);
        model.addAttribute("segment", segment);
        return "manager/segment-form";
    }

    @PostMapping("/{id}/segments/{segmentId}")
    public String updateSegment(@PathVariable Long id, @PathVariable Long segmentId, @ModelAttribute FlightSegment updated) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        FlightSegment segment = flightSegmentRepository.findById(segmentId)
                .orElseThrow(() -> new RuntimeException("Segment not found"));

        segment.setSequence(updated.getSequence());
        segment.setDepartureAirport(updated.getDepartureAirport());
        segment.setArrivalAirport(updated.getArrivalAirport());
        segment.setDepartureTime(updated.getDepartureTime());
        segment.setArrivalTime(updated.getArrivalTime());
        flightSegmentRepository.save(segment);

        syncFlightFromSegments(flight);
        return "redirect:/manager/flights/" + id + "/segments";
    }

    @PostMapping("/{id}/segments/{segmentId}/delete")
    public String deleteSegment(@PathVariable Long id, @PathVariable Long segmentId) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        flightSegmentRepository.deleteById(segmentId);
        syncFlightFromSegments(flight);
        return "redirect:/manager/flights/" + id + "/segments";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) String error, Model model) {
        Flight f = new Flight();
        f.setDepartureTime(LocalDateTime.now().plusDays(1));
        f.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        model.addAttribute("flight", f);
        model.addAttribute("aircraft", aircraftRepository.findAll());
        model.addAttribute("error", error);
        return "manager/flight-form";
    }

    @PostMapping
    public String create(@ModelAttribute Flight flight, @RequestParam(required = false) MultipartFile image) {
        try {
            if (flight.getAvailableSeats() == null && flight.getTotalSeats() != null) {
                flight.setAvailableSeats(flight.getTotalSeats());
            }

            if (image != null && !image.isEmpty()) {
                flight.setImagePath(fileStorageService.store(image));
            }

            syncComputedFieldsForDirectFlight(flight);
            flightRepository.save(flight);
            return "redirect:/manager/flights";
        } catch (DataIntegrityViolationException e) {
            return "redirect:/manager/flights/new?error=duplicate";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, @RequestParam(required = false) String error, Model model) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        model.addAttribute("flight", flight);
        model.addAttribute("aircraft", aircraftRepository.findAll());
        model.addAttribute("error", error);
        return "manager/flight-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Flight updated, @RequestParam(required = false) MultipartFile image) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        flight.setFlightNumber(updated.getFlightNumber());
        flight.setAirline(updated.getAirline());
        flight.setDepartureAirport(updated.getDepartureAirport());
        flight.setArrivalAirport(updated.getArrivalAirport());
        flight.setDepartureTime(updated.getDepartureTime());
        flight.setArrivalTime(updated.getArrivalTime());
        flight.setAircraftModel(updated.getAircraftModel());
        flight.setTotalSeats(updated.getTotalSeats());
        flight.setAvailableSeats(updated.getAvailableSeats());
        flight.setBasePrice(updated.getBasePrice());

        if (image != null && !image.isEmpty()) {
            flight.setImagePath(fileStorageService.store(image));
        }

        syncComputedFieldsForDirectFlight(flight);

        try {
            flightRepository.save(flight);
            return "redirect:/manager/flights";
        } catch (DataIntegrityViolationException e) {
            return "redirect:/manager/flights/" + id + "/edit?error=duplicate";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        flightRepository.deleteById(id);
        return "redirect:/manager/flights";
    }

    private void syncFlightFromSegments(Flight flight) {
        var segments = flightSegmentRepository.findByFlightOrderBySequenceAsc(flight);
        if (segments == null || segments.isEmpty()) {
            syncComputedFieldsForDirectFlight(flight);
            return;
        }

        FlightSegment first = segments.get(0);
        FlightSegment last = segments.get(segments.size() - 1);

        flight.setDepartureAirport(first.getDepartureAirport());
        flight.setArrivalAirport(last.getArrivalAirport());
        flight.setDepartureTime(first.getDepartureTime());
        flight.setArrivalTime(last.getArrivalTime());

        flight.setStopsCount(Math.max(0, segments.size() - 1));
        if (first.getDepartureTime() != null && last.getArrivalTime() != null) {
            flight.setDurationMinutes(Duration.between(first.getDepartureTime(), last.getArrivalTime()).toMinutes());
        }

        flightRepository.save(flight);
    }

    private void syncComputedFieldsForDirectFlight(Flight flight) {
        if (flight.getStopsCount() == null) {
            flight.setStopsCount(0);
        }
        if (flight.getStopsCount() != null && flight.getStopsCount() < 0) {
            flight.setStopsCount(0);
        }
        if (flight.getDepartureTime() != null && flight.getArrivalTime() != null) {
            flight.setDurationMinutes(Duration.between(flight.getDepartureTime(), flight.getArrivalTime()).toMinutes());
        }
    }
}
