package com.booking.reservation.repository;

import com.booking.reservation.entity.Reservation;
import com.booking.reservation.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {

    Page<Reservation> findByUsername(
            String username,
            Pageable pageable
    );

    Page<Reservation> findByStatusAndPriceBetween(
            ReservationStatus status,
            BigDecimal min,
            BigDecimal max,
            Pageable pageable
    );

    boolean existsByRoomIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            Long roomId,
            ReservationStatus status,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
}
