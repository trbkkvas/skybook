package com.skybook.repository;

import com.skybook.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    // Можно добавить кастомные методы поиска позже

    @Query("""
            select f
            from Flight f
            where lower(f.departureAirport) like lower(concat('%', :from, '%'))
              and lower(f.arrivalAirport) like lower(concat('%', :to, '%'))
              and f.departureTime >= :start
              and f.departureTime < :end
            order by f.basePrice asc, f.departureTime asc
            """)
    List<Flight> searchFlights(
            @Param("from") String from,
            @Param("to") String to,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
            select f
            from Flight f
            where (:from is null or :from = '' or lower(f.departureAirport) like lower(concat('%', :from, '%')))
              and (:to is null or :to = '' or lower(f.arrivalAirport) like lower(concat('%', :to, '%')))
              and (:airline is null or :airline = '' or lower(f.airline) like lower(concat('%', :airline, '%')))
              and f.departureTime >= :start
              and f.departureTime < :end
            order by f.basePrice asc, f.departureTime asc
            """)
    List<Flight> searchFlightsAdvanced(
            @Param("from") String from,
            @Param("to") String to,
            @Param("airline") String airline,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    Optional<Flight> findByFlightNumberIgnoreCase(String flightNumber);
}