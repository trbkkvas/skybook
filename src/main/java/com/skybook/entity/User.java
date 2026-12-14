package com.skybook.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String firstName;
    private String lastName;
    private String fullName;
    private String phoneNumber;

    private LocalDate birthDate;

    private String citizenship;

    private boolean blocked = false;
    private boolean emailConfirmed = false; // ДОБАВЬ ЭТО ПОЛЕ
    private String confirmationToken; // ДОБАВЬ ЭТО ПОЛЕ
    private String emailConfirmationCode;
    private LocalDateTime emailConfirmationCodeExpiresAt;
    private Integer emailConfirmationCodeAttempts = 0;
    private LocalDateTime emailConfirmationCodeLastSentAt;
    private String passwordResetToken;
    private LocalDateTime passwordResetExpiresAt;
    private String role = "USER";
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<Booking> bookings = new HashSet<>();

    // Конструктор для удобства
    public User(String email, String password, String firstName) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
    }
}