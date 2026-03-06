package com.booking.reservation.dto;

import com.booking.reservation.entity.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationRequest {

    @NotNull
    private Long roomId;

    @NotNull
    private ReservationStatus status;

    @NotNull
    @Positive
    private BigDecimal price;

//    @NotNull
    private LocalDateTime startTime;

//    @NotNull
    private LocalDateTime endTime;
}
