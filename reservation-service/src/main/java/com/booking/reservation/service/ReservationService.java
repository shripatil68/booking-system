package com.booking.reservation.service;

import com.booking.reservation.client.RoomClient;
import com.booking.reservation.dto.RoomResponse;
import com.booking.reservation.dto.ReservationRequest;
import com.booking.reservation.dto.ReservationResponse;
import com.booking.reservation.entity.Reservation;
import com.booking.reservation.entity.ReservationStatus;
import com.booking.reservation.exception.AccessDeniedException;
import com.booking.reservation.exception.ResourceNotFoundException;
import com.booking.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {

    private final ReservationRepository repository;
    private final RoomClient roomClient;

    // FETCH ALL ROOMS (FROM ROOM SERVICE)
    @Transactional(readOnly = true)
    public List<RoomResponse> getAllRooms() {
        return roomClient.getAllRooms();
    }

    // FETCH AVAILABLE ROOMS (BASED ON TIME RANGE)
    @Transactional(readOnly = true)
    public List<RoomResponse> getAvailableRooms(
            LocalDateTime start,
            LocalDateTime end
    ) {

        List<RoomResponse> rooms = roomClient.getAllRooms();

        return rooms.stream()
                .filter(RoomResponse::getActive)
                .filter(room ->
                        !repository
                                .existsByRoomIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                                        room.getId(),
                                        ReservationStatus.CONFIRMED,
                                        end,
                                        start
                                )
                )
                .collect(Collectors.toList());
    }

    // CREATE RESERVATION (DEFAULT = PENDING)
    public ReservationResponse create(ReservationRequest request) {

        request.setStartTime(LocalDateTime.now());
        request.setEndTime(LocalDateTime.now());

        validateTimeRange(request.getStartTime(), request.getEndTime());

        // Validate room exists
        RoomResponse room = roomClient.getRoomById(request.getRoomId());

        if (!room.getActive()) {
            throw new IllegalStateException("Room is not active");
        }

        String username = getLoggedInUsername();

        Reservation reservation = Reservation.builder()
                .roomId(request.getRoomId())
                .username(username)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .price(request.getPrice())
                .status(ReservationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        repository.save(reservation);

        return mapToResponse(reservation);
    }

    // CONFIRM RESERVATION (ADMIN ONLY)
    public ReservationResponse confirm(Long id) {

        if (!isAdmin()) {
            throw new AccessDeniedException("Only ADMIN can confirm reservations");
        }

        Reservation reservation = getReservation(id);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Only PENDING reservations can be confirmed");
        }

        // Validate room still active
        RoomResponse room = roomClient.getRoomById(reservation.getRoomId());
        if (!room.getActive()) {
            throw new IllegalStateException("Room is not active anymore");
        }

        // Re-check overlap before confirming
        boolean overlap =
                repository.existsByRoomIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                        reservation.getRoomId(),
                        ReservationStatus.CONFIRMED,
                        reservation.getEndTime(),
                        reservation.getStartTime()
                );

        if (overlap) {
            throw new IllegalStateException("Room already booked for this time range");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        repository.save(reservation);

        return mapToResponse(reservation);
    }

    // CANCEL RESERVATION
    public ReservationResponse cancel(Long id) {

        Reservation reservation = getReservation(id);

        String username = getLoggedInUsername();
        boolean isAdmin = isAdmin();

        if (!isAdmin && !reservation.getUsername().equals(username)) {
            throw new AccessDeniedException("You can cancel only your own reservations");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Reservation already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        repository.save(reservation);

        return mapToResponse(reservation);
    }

    // GET ALL RESERVATIONS (WITH OWNERSHIP FILTER)
    @Transactional(readOnly = true)
    public Page<ReservationResponse> getAll(Pageable pageable) {

        String username = getLoggedInUsername();
        boolean isAdmin = isAdmin();

        Page<Reservation> page;

        if (isAdmin) {
            page = repository.findAll(pageable);
        } else {
            page = repository.findByUsername(username, pageable);
        }

        return page.map(this::mapToResponse);
    }

    //HELPER METHODS

    private Reservation getReservation(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reservation not found"));
    }

    private void validateTimeRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start time and end time required");
        }
        if (start.isAfter(end) || start.isEqual(end)) {
            throw new IllegalArgumentException("Invalid time range");
        }
    }

    private String getLoggedInUsername() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
    }

    private boolean isAdmin() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .roomId(reservation.getRoomId())
                .username(reservation.getUsername())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .price(reservation.getPrice())
                .status(reservation.getStatus())
                .build();
    }
}