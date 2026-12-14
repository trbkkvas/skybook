package com.skybook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SkyBookApplication {
    public static void main(String[] args) {
        SpringApplication.run(SkyBookApplication.class, args);
        System.out.println("✅ SkyBook запущен на http://localhost:8080");
    }
}