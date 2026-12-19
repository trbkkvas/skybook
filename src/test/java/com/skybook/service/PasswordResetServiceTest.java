package com.skybook.service;

import com.skybook.entity.User;
import com.skybook.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailService emailService;

    // Реальный bcrypt, чтобы проверить, что пароль действительно хешируется
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private PasswordResetService service() {
        return new PasswordResetService(userRepository, passwordEncoder, emailService);
    }

    @Test
    void requestReset_existingUser_savesTokenAndSendsEmail() {
        User user = new User();
        user.setEmail("a@test.com");
        when(userRepository.findByEmail("a@test.com")).thenReturn(Optional.of(user));

        service().requestReset("a@test.com");

        assertNotNull(user.getPasswordResetToken());
        assertTrue(user.getPasswordResetExpiresAt().isAfter(LocalDateTime.now()));
        verify(userRepository).save(user);
        verify(emailService).sendPasswordResetEmail("a@test.com", user.getPasswordResetToken());
    }

    @Test
    void requestReset_unknownEmail_doesNothing() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());

        service().requestReset("nobody@test.com");

        verify(userRepository, never()).save(any());
        verify(emailService, never()).sendPasswordResetEmail(anyString(), anyString());
    }

    @Test
    void requestReset_blockedUser_doesNothing() {
        User user = new User();
        user.setEmail("b@test.com");
        user.setBlocked(true);
        when(userRepository.findByEmail("b@test.com")).thenReturn(Optional.of(user));

        service().requestReset("b@test.com");

        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPassword_validToken_changesPasswordAndClearsToken() {
        User user = new User();
        user.setPassword("old");
        user.setPasswordResetToken("tok");
        user.setPasswordResetExpiresAt(LocalDateTime.now().plusMinutes(30));
        when(userRepository.findByPasswordResetToken("tok")).thenReturn(Optional.of(user));

        service().resetPassword("tok", "newPass123");

        assertTrue(passwordEncoder.matches("newPass123", user.getPassword()));
        assertNull(user.getPasswordResetToken());
        assertNull(user.getPasswordResetExpiresAt());
        verify(userRepository).save(user);
    }

    @Test
    void resetPassword_expiredToken_throws() {
        User user = new User();
        user.setPasswordResetToken("tok");
        user.setPasswordResetExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(userRepository.findByPasswordResetToken("tok")).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class, () -> service().resetPassword("tok", "newPass123"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPassword_unknownToken_throws() {
        when(userRepository.findByPasswordResetToken("bad")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service().resetPassword("bad", "newPass123"));
    }

    @Test
    void resetPassword_shortPassword_throws() {
        assertThrows(IllegalArgumentException.class, () -> service().resetPassword("tok", "123"));
        verify(userRepository, never()).findByPasswordResetToken(anyString());
    }
}
