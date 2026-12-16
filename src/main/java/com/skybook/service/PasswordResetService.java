package com.skybook.service;

import com.skybook.entity.User;
import com.skybook.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Восстановление пароля (F.04): письмо со ссылкой -> установка нового пароля.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    public static final int MIN_PASSWORD_LENGTH = 6;
    private static final long TOKEN_LIFETIME_HOURS = 1;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    /**
     * Создаёт токен и отправляет письмо. Если пользователя нет, молча ничего не делает,
     * чтобы нельзя было узнать, какие email зарегистрированы.
     */
    public void requestReset(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        User user = userRepository.findByEmail(email.trim()).orElse(null);
        if (user == null || user.isBlocked()) {
            return;
        }

        String token = UUID.randomUUID().toString();
        user.setPasswordResetToken(token);
        user.setPasswordResetExpiresAt(LocalDateTime.now().plusHours(TOKEN_LIFETIME_HOURS));
        userRepository.save(user);

        try {
            emailService.sendPasswordResetEmail(user.getEmail(), token);
        } catch (Exception e) {
            log.error("Не удалось отправить письмо для сброса пароля на {}", user.getEmail(), e);
        }
    }

    /**
     * Устанавливает новый пароль по токену из письма.
     *
     * @throws IllegalArgumentException если токен неверный или просрочен, либо пароль слишком короткий
     */
    public void resetPassword(String token, String newPassword) {
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Пароль должен содержать минимум " + MIN_PASSWORD_LENGTH + " символов");
        }
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Ссылка недействительна");
        }

        User user = userRepository.findByPasswordResetToken(token.trim())
                .orElseThrow(() -> new IllegalArgumentException("Ссылка недействительна или уже использована"));

        if (user.getPasswordResetExpiresAt() == null
                || user.getPasswordResetExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Срок действия ссылки истёк. Запросите новую");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiresAt(null);
        userRepository.save(user);
    }
}
