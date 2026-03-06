package com.booking.reservation.controller;

import com.booking.reservation.dto.ReservationRequest;
import com.booking.reservation.dto.ReservationResponse;
import com.booking.reservation.dto.RoomResponse;
import com.booking.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservation Management", description = "Endpoints for creating and managing bookings")
public class ReservationController {

    private final ReservationService service;

    @Operation(summary = "Get all available rooms", description = "Calls the Room Microservice to fetch available resources")
    @GetMapping("/rooms")
    public ResponseEntity<List<RoomResponse>> getAllRooms() {
        return ResponseEntity.ok(service.getAllRooms());
    }

    @Operation(summary = "Create a new reservation", description = "Initial status will be PENDING")
    @PostMapping
    public ResponseEntity<ReservationResponse> create(@RequestBody ReservationRequest request) {
        return new ResponseEntity<>(service.create(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Confirm a booking")
    @PutMapping("/{id}/confirm")
    public ResponseEntity<ReservationResponse> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(service.confirm(id));
    }

    @Operation(summary = "Cancel a booking")
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancel(id));
    }

    @Operation(summary = "List reservations", description = "ADMIN sees all; USER sees only their own")
    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(service.getAll(pageable).getContent());
    }
}