package com.skybook.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "aircraft")
@Data
public class Aircraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private String manufacturer;

    @Column(nullable = false)
    private Integer capacity;

    @Column(unique = true)
    private String registrationNumber;

    private Integer economySeats;
    private Integer businessSeats;
    private Integer firstSeats;

    private String imagePath;
}
