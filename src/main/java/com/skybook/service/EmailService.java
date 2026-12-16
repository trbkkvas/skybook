package com.skybook.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.skybook.entity.Booking;
import com.skybook.entity.Flight;
import com.skybook.entity.Passenger;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public void sendConfirmationEmail(String toEmail, String code, String username) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name());

            String textContent = "Добро пожаловать в SkyBook Airlines!\n" +
                    "\n" +
                    "Ваш код подтверждения регистрации: " + code + "\n";

            helper.setFrom("SkyBook Airlines <" + fromEmail + ">");
            helper.setTo(toEmail);
            helper.setSubject("Код подтверждения SkyBook Airlines");
            helper.setText(textContent, false);

            mailSender.send(message);

            log.info("✅ Письмо отправлено с {} на {}", fromEmail, toEmail);
            log.info("🔢 Код подтверждения отправлен на email");

        } catch (Exception e) {
            log.error("❌ Ошибка отправки на {}", toEmail, e);
            throw new IllegalStateException("Email send failed", e);
        }
    }

    public void sendPasswordResetEmail(String toEmail, String token) {
        String link = baseUrl + "/reset-password?token=" + token;
        String text = "Вы запросили сброс пароля в SkyBook Airlines.\n\n"
                + "Чтобы задать новый пароль, перейдите по ссылке (действует 1 час):\n"
                + link + "\n\n"
                + "Если это были не вы, просто проигнорируйте письмо.";
        sendPlainText(toEmail, "Сброс пароля SkyBook Airlines", text);
    }

    public void sendTicketEmail(String toEmail, Booking booking) {
        sendPlainText(toEmail, "Ваш электронный билет SkyBook, бронь #" + booking.getId(), buildTicketText(booking));
    }

    String buildTicketText(Booking booking) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        Flight flight = booking.getFlight();

        StringBuilder sb = new StringBuilder();
        sb.append("Спасибо за покупку! Оплата прошла успешно.\n\n");
        sb.append("ЭЛЕКТРОННЫЙ БИЛЕТ, бронирование #").append(booking.getId()).append("\n");
        sb.append("Статус: ").append(booking.getStatus()).append("\n\n");

        if (flight != null) {
            sb.append("Рейс: ").append(flight.getFlightNumber());
            if (flight.getAirline() != null) {
                sb.append(" (").append(flight.getAirline()).append(")");
            }
            sb.append("\n");
            sb.append("Маршрут: ").append(flight.getDepartureAirport())
                    .append(" -> ").append(flight.getArrivalAirport()).append("\n");
            if (flight.getDepartureTime() != null) {
                sb.append("Вылет: ").append(flight.getDepartureTime().format(fmt)).append("\n");
            }
            if (flight.getArrivalTime() != null) {
                sb.append("Прилёт: ").append(flight.getArrivalTime().format(fmt)).append("\n");
            }
        }

        sb.append("\nПассажиры:\n");
        if (booking.getPassengers() != null) {
            for (Passenger p : booking.getPassengers()) {
                sb.append(" - ").append(p.getFullName())
                        .append(", паспорт: ").append(p.getPassportNumber()).append("\n");
            }
        }

        sb.append("\nСумма: ").append(booking.getTotalPrice()).append(" сом\n");
        sb.append("\nПриятного полёта!\nSkyBook Airlines");
        return sb.toString();
    }

    private void sendPlainText(String toEmail, String subject, String text) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
            helper.setFrom("SkyBook Airlines <" + fromEmail + ">");
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(text, false);
            mailSender.send(message);
            log.info("Письмо '{}' отправлено на {}", subject, toEmail);
        } catch (Exception e) {
            log.error("Ошибка отправки письма на {}", toEmail, e);
            throw new IllegalStateException("Email send failed", e);
        }
    }
}
