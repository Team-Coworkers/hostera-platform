package com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;

import java.util.List;

/** Status of a room on each day of the availability calendar. */
public record RoomAvailability(Room room, List<RoomDayStatus> days) {
    public RoomAvailability {
        days = List.copyOf(days);
    }
}
