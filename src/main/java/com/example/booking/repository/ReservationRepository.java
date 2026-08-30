package com.example.booking.repository;

import com.example.booking.entity.Reservation;
import com.example.booking.entity.ReservationStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            select r from Reservation r
            where r.user.username = :username
            and (:status is null or r.status = :status)
            and (:minPrice is null or r.price >= :minPrice)
            and (:maxPrice is null or r.price <= :maxPrice)
            """)
    Page<Reservation> searchOwn(
            @Param("username") String username,
            @Param("status") ReservationStatus status,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );

    @Query("""
            select r from Reservation r
            where (:status is null or r.status = :status)
            and (:minPrice is null or r.price >= :minPrice)
            and (:maxPrice is null or r.price <= :maxPrice)
            """)
    Page<Reservation> searchAll(
            @Param("status") ReservationStatus status,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );

    Optional<Reservation> findByIdAndUserUsername(
            Long id,
            String username
    );
}