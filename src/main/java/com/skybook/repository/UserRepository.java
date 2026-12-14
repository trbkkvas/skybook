package com.skybook.repository;

import com.skybook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // ДОБАВЬ ЭТОТ МЕТОД
    Optional<User> findByConfirmationToken(String token);

    Optional<User> findByPasswordResetToken(String token);

    @Query("""
            select u
            from User u
            where (:q is null or :q = '' or lower(u.email) like lower(concat('%', :q, '%'))
                   or lower(coalesce(u.fullName, '')) like lower(concat('%', :q, '%'))
                   or lower(coalesce(u.firstName, '')) like lower(concat('%', :q, '%'))
                   or lower(coalesce(u.lastName, '')) like lower(concat('%', :q, '%')))
              and (:role is null or :role = '' or u.role = :role)
              and (:blocked is null or u.blocked = :blocked)
            order by u.createdAt desc
            """)
    List<User> adminSearchUsers(
            @Param("q") String q,
            @Param("role") String role,
            @Param("blocked") Boolean blocked
    );

    long countByBlockedTrue();

    long countByBlockedFalse();

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}