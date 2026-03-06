package com.booking.room.dto;

import lombok.*;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomResponse {

    private Long id;
    private String name;
    private String type;
    private String description;
    private Integer capacity;
    private Boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}