package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** Status of a room on each day of the availability calendar. */
@Schema(name = "RoomAvailability")
public record RoomAvailabilityResource(
        @Schema(example = "1") Long roomId,
        @Schema(example = "201") String number,
        @Schema(example = "1") Long roomTypeId,
        @Schema(example = "2") Integer floor,
        List<RoomDayStatusResource> days) {
}
