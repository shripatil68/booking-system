package com.booking.room.service.impl;

import com.booking.room.dto.RoomRequest;
import com.booking.room.dto.RoomResponse;
import com.booking.room.entity.Room;
import com.booking.room.exception.ResourceNotFoundException;
import com.booking.room.mapper.RoomMapper;
import com.booking.room.repository.RoomRepository;
import com.booking.room.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional // Ensures database integrity for all write operations
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<RoomResponse> getAllRooms(Pageable pageable) {
        log.debug("Fetching paginated rooms: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return roomRepository.findAll(pageable)
                .map(roomMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> getAllRooms() {
        log.info("Fetching all rooms for internal service call");
        return roomRepository.findAll().stream()
                .map(roomMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse getRoomById(Long id) {
        log.debug("Fetching room details for ID: {}", id);
        return roomRepository.findById(id)
                .map(roomMapper::toResponse)
                .orElseThrow(() -> {
                    log.error("Room not found with ID: {}", id);
                    return new ResourceNotFoundException("Room not found with id: " + id);
                });
    }

    @Override
    public RoomResponse createRoom(RoomRequest request) {
        log.info("Creating new room with name: {}", request.getName());

        // Business Logic: Check if room name already exists to prevent duplicates
        if (roomRepository.existsByName(request.getName())) {
            log.warn("Room creation failed: Name '{}' already exists", request.getName());
            throw new IllegalStateException("Room name already exists");
        }

        Room room = roomMapper.toEntity(request);
        Room saved = roomRepository.save(room);

        log.info("Successfully created room with ID: {}", saved.getId());
        return roomMapper.toResponse(saved);
    }

    @Override
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        log.info("Updating room ID: {}", id);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));

        // Use MapStruct if possible, otherwise manual update is fine for small entities
        room.setName(request.getName());
        room.setType(request.getType());
        room.setDescription(request.getDescription());
        room.setCapacity(request.getCapacity());
        room.setActive(request.getActive());

        Room updated = roomRepository.save(room);
        log.info("Successfully updated room ID: {}", id);
        return roomMapper.toResponse(updated);
    }

    @Override
    public void deleteRoom(Long id) {
        log.warn("Attempting to delete room ID: {}", id);

        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room not found with id: " + id);
        }

        // Logic: You might want to check if there are active reservations before deleting
        roomRepository.deleteById(id);
        log.info("Room ID: {} deleted successfully", id);
    }
}
