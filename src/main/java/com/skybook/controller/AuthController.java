package com.skybook.controller;

import com.skybook.dto.AuthRequest;
import com.skybook.entity.User;
import com.skybook.repository.UserRepository;
import com.skybook.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService; // ДОБАВЬ ЭТО

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        Map<String, String> response = new HashMap<>();

        String email = request.get("email");
        String password = request.get("password");
        String fullName = request.get("fullName");

        String firstName = request.get("firstName");
        String lastName = request.get("lastName");
        String birthDateRaw = request.get("birthDate");
        String citizenship = request.get("citizenship");

        String phoneNumber = request.get("phoneNumber");

        String effectiveFullName = (fullName != null && !fullName.isBlank())
                ? fullName
                : ((firstName == null ? "" : firstName.trim()) + " " + (lastName == null ? "" : lastName.trim())).trim();

        if (email == null || email.isBlank()
                || password == null || password.isBlank()
                || phoneNumber == null || phoneNumber.isBlank()
                || effectiveFullName == null || effectiveFullName.isBlank()
                || lastName == null || lastName.isBlank()
                || birthDateRaw == null || birthDateRaw.isBlank()
                || citizenship == null || citizenship.isBlank()) {
            response.put("error", "Заполните все поля");
            return ResponseEntity.badRequest().body(response);
        }

        LocalDate birthDate;
        try {
            birthDate = LocalDate.parse(birthDateRaw);
        } catch (Exception e) {
            response.put("error", "Некорректная дата рождения");
            return ResponseEntity.badRequest().body(response);
        }

        if (userRepository.existsByEmail(email)) {
            response.put("error", "Email уже используется");
            return ResponseEntity.badRequest().body(response);
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstName(firstName != null && !firstName.isBlank() ? firstName : effectiveFullName);
        user.setLastName(lastName);
        user.setFullName(effectiveFullName);
        user.setPhoneNumber(phoneNumber);
        user.setBirthDate(birthDate);
        user.setCitizenship(citizenship);
        user.setRole("USER");
        user.setEmailConfirmed(false); // УСТАНОВИ false
        user.setCreatedAt(LocalDateTime.now());

        String emailCode = String.format("%04d", ThreadLocalRandom.current().nextInt(0, 10000));
        user.setEmailConfirmationCode(emailCode);
        user.setEmailConfirmationCodeExpiresAt(LocalDateTime.now().plusMinutes(10));
        user.setEmailConfirmationCodeAttempts(0);
        user.setEmailConfirmationCodeLastSentAt(LocalDateTime.now());
        user.setConfirmationToken(null);

        userRepository.save(user);

        try {
            emailService.sendConfirmationEmail(email, emailCode, effectiveFullName);
        } catch (Exception e) {
            userRepository.delete(user);
            response.put("error", "Не удалось отправить письмо подтверждения. Проверьте настройки SMTP.");
            return ResponseEntity.badRequest().body(response);
        }

        response.put("message", "Регистрация успешна. Проверьте вашу почту и введите код подтверждения.");
        response.put("email", email);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-code")
    public ResponseEntity<?> verifyCode(@RequestBody Map<String, String> request) {
        Map<String, String> response = new HashMap<>();

        String email = request.get("email");
        String code = request.get("code");

        if (email == null || email.isBlank() || code == null || code.isBlank()) {
            response.put("error", "Введите email и код");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            response.put("error", "Пользователь не найден");
            return ResponseEntity.badRequest().body(response);
        }

        if (user.isEmailConfirmed()) {
            response.put("message", "Email уже подтвержден");
            return ResponseEntity.ok(response);
        }

        if (user.getEmailConfirmationCode() == null || user.getEmailConfirmationCodeExpiresAt() == null) {
            response.put("error", "Код не найден. Запросите новый код.");
            return ResponseEntity.badRequest().body(response);
        }

        if (user.getEmailConfirmationCodeExpiresAt().isBefore(LocalDateTime.now())) {
            response.put("error", "Срок действия кода истек. Запросите новый код.");
            return ResponseEntity.badRequest().body(response);
        }

        if (user.getEmailConfirmationCodeAttempts() != null && user.getEmailConfirmationCodeAttempts() >= 5) {
            response.put("error", "Слишком много попыток. Запросите новый код.");
            return ResponseEntity.badRequest().body(response);
        }

        if (!user.getEmailConfirmationCode().equals(code)) {
            user.setEmailConfirmationCodeAttempts((user.getEmailConfirmationCodeAttempts() == null ? 0 : user.getEmailConfirmationCodeAttempts()) + 1);
            userRepository.save(user);
            response.put("error", "Неверный код");
            return ResponseEntity.badRequest().body(response);
        }

        user.setEmailConfirmed(true);
        user.setEmailConfirmationCode(null);
        user.setEmailConfirmationCodeExpiresAt(null);
        user.setEmailConfirmationCodeAttempts(0);
        user.setEmailConfirmationCodeLastSentAt(null);
        user.setConfirmationToken(null);
        userRepository.save(user);

        response.put("message", "Email успешно подтвержден! Теперь вы можете войти в систему.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-code")
    public ResponseEntity<?> resendCode(@RequestBody Map<String, String> request) {
        Map<String, String> response = new HashMap<>();

        String email = request.get("email");
        if (email == null || email.isBlank()) {
            response.put("error", "Введите email");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            response.put("error", "Пользователь не найден");
            return ResponseEntity.badRequest().body(response);
        }

        if (user.isEmailConfirmed()) {
            response.put("message", "Email уже подтвержден");
            return ResponseEntity.ok(response);
        }

        LocalDateTime now = LocalDateTime.now();
        if (user.getEmailConfirmationCodeLastSentAt() != null && user.getEmailConfirmationCodeLastSentAt().plusSeconds(60).isAfter(now)) {
            response.put("error", "Код уже был отправлен недавно. Попробуйте позже.");
            return ResponseEntity.badRequest().body(response);
        }

        String emailCode = String.format("%04d", ThreadLocalRandom.current().nextInt(0, 10000));
        user.setEmailConfirmationCode(emailCode);
        user.setEmailConfirmationCodeExpiresAt(now.plusMinutes(10));
        user.setEmailConfirmationCodeAttempts(0);
        user.setEmailConfirmationCodeLastSentAt(now);
        userRepository.save(user);

        try {
            emailService.sendConfirmationEmail(user.getEmail(), emailCode, user.getFullName() == null ? "" : user.getFullName());
        } catch (Exception e) {
            response.put("error", "Не удалось отправить письмо подтверждения. Проверьте настройки SMTP.");
            return ResponseEntity.badRequest().body(response);
        }

        response.put("message", "Код подтверждения отправлен повторно");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/confirm")
    public ResponseEntity<?> confirmEmail(@RequestParam String token) {
        Map<String, String> response = new HashMap<>();

        User user = userRepository.findByConfirmationToken(token)
                .orElse(null);

        if (user == null) {
            response.put("error", "Неверный или устаревший токен подтверждения");
            return ResponseEntity.badRequest().body(response);
        }

        if (user.isEmailConfirmed()) {
            response.put("message", "Email уже был подтвержден ранее");
            return ResponseEntity.ok(response);
        }

        user.setEmailConfirmed(true);
        user.setConfirmationToken(null); // Удаляем токен после подтверждения
        userRepository.save(user);

        response.put("message", "Email успешно подтвержден! Теперь вы можете войти в систему.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        Map<String, String> response = new HashMap<>();

        User user = userRepository.findByEmail(request.email())
                .orElse(null);

        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            response.put("error", "Неверный email или пароль");
            return ResponseEntity.badRequest().body(response);
        }

        if (user.isBlocked()) {
            response.put("error", "Аккаунт заблокирован");
            return ResponseEntity.badRequest().body(response);
        }

        // Проверяем, подтвержден ли email
        if (!user.isEmailConfirmed()) {
            response.put("error", "Email не подтвержден. Проверьте вашу почту.");
            response.put("needsConfirmation", "true");
            response.put("email", user.getEmail());
            return ResponseEntity.badRequest().body(response);
        }

        response.put("message", "Вход успешен");
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("firstName", user.getFirstName());
        return ResponseEntity.ok(response);
    }
}