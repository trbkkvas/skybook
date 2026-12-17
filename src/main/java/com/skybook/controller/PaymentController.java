package com.skybook.controller;

import com.skybook.entity.Booking;
import com.skybook.service.BookingService;
import com.skybook.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/payments")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final BookingService bookingService;
    private final EmailService emailService;

    @GetMapping("/{bookingId}")
    public String paymentPage(@PathVariable Long bookingId, Principal principal, Model model) {
        Booking booking = bookingService.getBookingForUser(principal.getName(), bookingId);
        model.addAttribute("booking", booking);
        return "payments/payment";
    }

    @PostMapping("/{bookingId}/pay")
    public String pay(
            @PathVariable Long bookingId,
            @RequestParam String cardNumber,
            @RequestParam String expiry,
            @RequestParam String cvv,
            @RequestParam String holderName,
            Principal principal,
            Model model
    ) {
        String error = validateCardForm(cardNumber, expiry, cvv, holderName);
        if (error != null) {
            Booking booking = bookingService.getBookingForUser(principal.getName(), bookingId);
            model.addAttribute("booking", booking);
            model.addAttribute("error", error);
            return "payments/payment";
        }

        Booking before = bookingService.getBookingForUser(principal.getName(), bookingId);
        boolean wasPending = "PENDING".equalsIgnoreCase(before.getStatus());

        Booking confirmed = bookingService.confirmPayment(principal.getName(), bookingId);

        // Электронный билет на почту. Ошибка почты не должна ломать оплату.
        if (wasPending && "CONFIRMED".equalsIgnoreCase(confirmed.getStatus())) {
            try {
                emailService.sendTicketEmail(principal.getName(), confirmed);
            } catch (Exception e) {
                log.warn("Не удалось отправить билет на почту для брони {}", bookingId, e);
            }
        }
        return "redirect:/payments/" + bookingId + "/success";
    }

    private String validateCardForm(String cardNumber, String expiry, String cvv, String holderName) {
        String cn = cardNumber == null ? "" : cardNumber.trim();
        String ex = expiry == null ? "" : expiry.trim();
        String c = cvv == null ? "" : cvv.trim();
        String hn = holderName == null ? "" : holderName.trim();

        if (hn.isBlank()) {
            return "Укажите имя держателя карты";
        }
        if (!cn.matches("\\d{16}")) {
            return "Номер карты должен содержать ровно 16 цифр";
        }
        if (!c.matches("\\d{3}")) {
            return "CVV должен содержать 3 цифры";
        }
        if (!ex.matches("\\d{4}")) {
            return "Срок действия должен содержать 4 цифры (MMYY)";
        }

        int month;
        try {
            month = Integer.parseInt(ex.substring(0, 2));
        } catch (RuntimeException e) {
            return "Некорректный срок действия";
        }
        if (month < 1 || month > 12) {
            return "Некорректный месяц в сроке действия";
        }

        return null;
    }

    @GetMapping("/{bookingId}/success")
    public String success(@PathVariable Long bookingId, Principal principal, Model model) {
        Booking booking = bookingService.getBookingForUser(principal.getName(), bookingId);
        model.addAttribute("booking", booking);
        return "payments/success";
    }
}
