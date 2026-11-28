package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

/** Status of a room on one date. */
@Schema(name = "RoomDayStatus")
public record RoomDayStatusResource(
        @Schema(example = "2026-12-01") LocalDate date,
        @Schema(example = "booked") String status) {
}
