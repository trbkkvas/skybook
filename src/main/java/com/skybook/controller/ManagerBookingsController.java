package com.skybook.controller;

import com.skybook.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/manager/bookings")
@PreAuthorize("hasRole('CONTENT_MANAGER')")
@RequiredArgsConstructor
public class ManagerBookingsController {

    private final BookingRepository bookingRepository;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("bookings", bookingRepository.findAll());
        return "manager/bookings";
    }
}
