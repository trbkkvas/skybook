package com.skybook.config;

import com.skybook.entity.User;
import com.skybook.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        upsertFixedAccount(
                "admin@skybook.com",
                "AdminPass2024!",
                RoleConstants.ROLE_ADMIN,
                "Admin"
        );

        upsertFixedAccount(
                "manager@skybook.com",
                "ManagerPass2024!",
                RoleConstants.ROLE_CONTENT_MANAGER,
                "Manager"
        );
    }

    private void upsertFixedAccount(String email, String rawPassword, String role, String firstName) {
        User user = userRepository.findByEmail(email).orElseGet(User::new);

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));

        user.setRole(role);
        user.setBlocked(false);
        user.setEmailConfirmed(true);

        user.setFirstName(firstName);
        user.setFullName(firstName);

        user.setConfirmationToken(null);
        user.setEmailConfirmationCode(null);
        user.setEmailConfirmationCodeExpiresAt(null);
        user.setEmailConfirmationCodeAttempts(0);
        user.setEmailConfirmationCodeLastSentAt(null);

        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDateTime.now());
        }

        userRepository.save(user);
    }
}
