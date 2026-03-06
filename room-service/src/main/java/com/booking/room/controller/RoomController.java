package com.booking.room.controller;

import com.booking.room.dto.RoomRequest;
import com.booking.room.dto.RoomResponse;
import com.booking.room.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/rooms") // Standard versioned path
@RequiredArgsConstructor
@Tag(name = "Room Management", description = "Operations for managing bookable resources (Rooms)")
public class RoomController {

    private final RoomService roomService;

    @Operation(summary = "Get all rooms (Paginated)", description = "Accessible by both ADMIN and USER")
    @GetMapping("/paginated")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Page<RoomResponse>> getAllRoomsPaginated(Pageable pageable) {
        log.info("Fetching paginated rooms - Page: {}, Size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(roomService.getAllRooms(pageable));
    }

    @Operation(summary = "Get all rooms (List)", description = "Internal/Full list access")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<List<RoomResponse>> getAllRooms() {
        log.info("Fetching full room list");
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @Operation(summary = "Get room by ID")
    @ApiResponse(responseCode = "200", description = "Found the room")
    @ApiResponse(responseCode = "404", description = "Room not found")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<RoomResponse> getRoomById(@PathVariable Long id) {
        log.info("Fetching room with ID: {}", id);
        return ResponseEntity.ok(roomService.getRoomById(id));
    }

    @Operation(summary = "Create a new room", description = "Strictly restricted to ADMIN role")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        log.info("ADMIN creating new room: {}", request.getName());
        return new ResponseEntity<>(roomService.createRoom(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Update an existing room")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponse> updateRoom(@PathVariable Long id,
                                                   @Valid @RequestBody RoomRequest request) {
        log.info("ADMIN updating room ID: {}", id);
        return ResponseEntity.ok(roomService.updateRoom(id, request));
    }

    @Operation(summary = "Delete a room")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        log.info("ADMIN deleting room ID: {}", id);
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build(); // Standard 204 No Content for successful deletes
    }
}