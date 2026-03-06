package com.booking.room.mapper;


import com.booking.room.dto.RoomRequest;
import com.booking.room.dto.RoomResponse;
import com.booking.room.entity.Room;
import org.springframework.stereotype.Component;

@Component
public class RoomMapper {

    public Room toEntity(RoomRequest request) {
        if (request == null) return null;

        return Room.builder()
                .name(request.getName())
                .type(request.getType())
                .description(request.getDescription())
                .capacity(request.getCapacity())
                .active(request.getActive())
                .build();
    }

    public RoomResponse toResponse(Room room) {
        if (room == null) return null;

        return RoomResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .type(room.getType())
                .description(room.getDescription())
                .capacity(room.getCapacity())
                .active(room.getActive())
                .createdAt(room.getCreatedAt())
                .updatedAt(room.getUpdatedAt())
                .build();
    }
}