package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Operational status of a room from the start to the end date, both included; {@code available} clears those days. */
@Schema(name = "SetRoomStatus")
public record SetRoomStatusResource(
        @NotBlank @Schema(example = "out-of-service", allowableValues = {"available", "blocked", "out-of-service", "needs-cleaning"}) String status,
        @NotNull @Schema(example = "2026-12-01") LocalDate startDate,
        @NotNull @Schema(example = "2026-12-03") LocalDate endDate,
        @Size(max = 240) @Schema(example = "Air conditioning maintenance") String reason) {
}
