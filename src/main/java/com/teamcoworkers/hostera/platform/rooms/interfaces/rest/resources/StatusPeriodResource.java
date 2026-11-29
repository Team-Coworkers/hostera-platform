package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

/** Days on which a room has an operational status. */
@Schema(name = "StatusPeriod")
public record StatusPeriodResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        @Schema(example = "14") Long roomId,
        @Schema(example = "out-of-service") String status,
        @Schema(example = "2026-12-01") LocalDate startDate,
        @Schema(example = "2026-12-03") LocalDate endDate,
        @Schema(example = "Air conditioning maintenance") String reason) {
}
