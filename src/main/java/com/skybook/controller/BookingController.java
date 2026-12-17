package com.skybook.controller;

import com.skybook.entity.Booking;
import com.skybook.entity.FlightSegment;
import com.skybook.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/bookings")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // Мои бронирования
    @GetMapping("/my")
    public String myBookings(Principal principal, Model model) {
        List<Booking> bookings = bookingService.getBookingsForUser(principal.getName());

        Map<Long, Boolean> canCancel = new HashMap<>();
        for (Booking b : bookings) {
            canCancel.put(b.getId(), bookingService.canCancel(b));
        }

        model.addAttribute("bookings", bookings);
        model.addAttribute("canCancel", canCancel);
        return "bookings/my-bookings";
    }

    @GetMapping("/{id}")
    public String bookingDetails(@PathVariable Long id, Principal principal, Model model) {
        Booking booking = bookingService.getBookingForUser(principal.getName(), id);
        model.addAttribute("booking", booking);
        model.addAttribute("canCancel", bookingService.canCancel(booking));

        List<FlightSegment> segments = booking.getFlight() != null
                ? booking.getFlight().getSegments().stream().toList()
                : List.of();

        Map<Long, Long> waitMinutes = new HashMap<>();
        for (int i = 0; i + 1 < segments.size(); i++) {
            FlightSegment cur = segments.get(i);
            FlightSegment next = segments.get(i + 1);
            if (cur.getArrivalTime() != null && next.getDepartureTime() != null) {
                waitMinutes.put(cur.getId(), Duration.between(cur.getArrivalTime(), next.getDepartureTime()).toMinutes());
            }
        }

        model.addAttribute("segments", segments);
        model.addAttribute("waitMinutes", waitMinutes);
        return "bookings/booking-details";
    }

    // Создание бронирования
    @PostMapping("/create")
    public String createBooking(
            @RequestParam Long flightId,
            @RequestParam String passengerName,
            @RequestParam String passportNumber,
            Principal principal) {
        Booking booking = bookingService.createBooking(principal.getName(), flightId, passengerName, passportNumber);
        return "redirect:/payments/" + booking.getId();
    }

    // Отмена бронирования
    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, Principal principal) {
        bookingService.cancelBooking(principal.getName(), id);
        return "redirect:/bookings/" + id;
    }
}