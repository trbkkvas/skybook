package com.skybook.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.SecurityFilterChain;

import com.skybook.config.RoleConstants;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Публичные пути
                        .requestMatchers(
                                "/", "/index.html",
                                "/register",
                                "/login",
                                "/verify-email",
                                "/forgot-password", "/reset-password",
                                "/flights/search", "/flights/results",
                                "/api/flights/**",
                                "/css/**", "/js/**", "/images/**", "/uploads/**", "/favicon.ico",
                                "/api/auth/**",
                                "/ping", "/test", "/health"
                        ).permitAll()

                        .requestMatchers("/api/admin/**", "/admin", "/admin/**").hasRole(RoleConstants.ROLE_ADMIN)
                        .requestMatchers("/manager", "/manager/**").hasRole(RoleConstants.ROLE_CONTENT_MANAGER)

                        .requestMatchers(
                                "/bookings/**",
                                "/flights/*/book",
                                "/flights/book",
                                "/payments/**"
                        ).hasRole(RoleConstants.ROLE_USER)
                        // Остальное требует аутентификации
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(authenticationSuccessHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new RoleBasedAuthenticationSuccessHandler();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}