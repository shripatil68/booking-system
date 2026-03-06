package com.booking.reservation.client;


import com.booking.reservation.dto.RoomResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(
        name = "room-service",
        url = "http://localhost:8082/room-api" // match room context path
)
public interface RoomClient {


    @GetMapping("/rooms")
    List<RoomResponse> getAllRooms();

    @GetMapping("/{id}")
    RoomResponse getRoomById(@PathVariable Long id);
}