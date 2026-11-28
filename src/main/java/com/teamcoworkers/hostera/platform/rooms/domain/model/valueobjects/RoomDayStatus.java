package com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects;

import java.time.LocalDate;

/** Status of a room on one date. */
public record RoomDayStatus(LocalDate date, DayStatus status) {
}
