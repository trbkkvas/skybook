package com.skybook.controller;

import com.skybook.entity.Booking;
import com.skybook.entity.User;
import com.skybook.repository.BookingRepository;
import com.skybook.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    @GetMapping("/users")
    public List<User> getAllUsers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean blocked
    ) {
        return userRepository.adminSearchUsers(q, role, blocked);
    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PostMapping("/users/{id}/block")
    public User blockUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setBlocked(true);
        return userRepository.save(user);
    }

    @PostMapping("/users/{id}/unblock")
    public User unblockUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setBlocked(false);
        return userRepository.save(user);
    }

    @GetMapping("/bookings")
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @GetMapping("/bookings/{id}")
    public Booking getBooking(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        Map<String, Object> out = new HashMap<>();

        long totalUsers = userRepository.count();
        long blockedUsers = userRepository.countByBlockedTrue();
        long activeUsers = userRepository.countByBlockedFalse();
        long bookings = bookingRepository.count();

        out.put("totalUsers", totalUsers);
        out.put("blockedUsers", blockedUsers);
        out.put("activeUsers", activeUsers);
        out.put("totalBookings", bookings);

        if (startDate != null && !startDate.isBlank() && endDate != null && !endDate.isBlank()) {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            LocalDateTime startDt = start.atStartOfDay();
            LocalDateTime endDt = end.plusDays(1).atStartOfDay();
            out.put("newRegistrations", userRepository.countByCreatedAtBetween(startDt, endDt));
        }

        return out;
    }

    @GetMapping("/finance")
    public Map<String, Object> getFinanceReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        LocalDateTime startDt = LocalDateTime.of(1970, 1, 1, 0, 0);
        LocalDateTime endDt = LocalDateTime.of(2100, 1, 1, 0, 0);

        if (startDate != null && !startDate.isBlank()) {
            startDt = LocalDate.parse(startDate).atStartOfDay();
        }
        if (endDate != null && !endDate.isBlank()) {
            endDt = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
        }

        Number totalPaidRaw = bookingRepository.sumConfirmedTotalPrice(startDt, endDt);
        double totalPaid = totalPaidRaw == null ? 0.0 : totalPaidRaw.doubleValue();
        double commission = totalPaid * 0.08;
        double airlinePayout = totalPaid * 0.92;
        long confirmedCount = bookingRepository.countConfirmed(startDt, endDt);

        Map<String, Object> out = new HashMap<>();
        out.put("totalPaid", totalPaid);
        out.put("skybookCommission", commission);
        out.put("airlinePayout", airlinePayout);
        out.put("confirmedBookings", confirmedCount);
        return out;
    }
}