package com.skybook.repository;

import com.skybook.entity.Booking;
import com.skybook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser(User user);

    List<Booking> findByUserOrderByBookingDateDesc(User user);

    Optional<Booking> findByIdAndUser(Long id, User user);

    @Query("""
            select sum(b.totalPrice)
            from Booking b
            where b.status = 'CONFIRMED'
              and b.bookingDate >= :start
              and b.bookingDate < :end
            """)
    Number sumConfirmedTotalPrice(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("""
            select count(b)
            from Booking b
            where b.status = 'CONFIRMED'
              and b.bookingDate >= :start
              and b.bookingDate < :end
            """)
    long countConfirmed(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
