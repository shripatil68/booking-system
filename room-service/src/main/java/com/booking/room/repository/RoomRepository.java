package com.booking.room.repository;

import com.booking.room.entity.Room;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByName(@NotBlank(message = "Room name is required") String name);
}