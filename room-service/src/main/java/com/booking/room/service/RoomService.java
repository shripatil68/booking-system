package com.booking.room.service;

import com.booking.room.dto.RoomRequest;
import com.booking.room.dto.RoomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoomService {

    Page<RoomResponse> getAllRooms(Pageable pageable);

    RoomResponse getRoomById(Long id);

    RoomResponse createRoom(RoomRequest request);

    RoomResponse updateRoom(Long id, RoomRequest request);

    void deleteRoom(Long id);

    List<RoomResponse> getAllRooms();
}