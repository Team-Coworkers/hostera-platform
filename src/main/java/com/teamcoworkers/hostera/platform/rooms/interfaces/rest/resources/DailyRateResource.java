package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Price of one night of a room type under a rate plan. */
@Schema(name = "DailyRate")
public record DailyRateResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        @Schema(example = "1") Long ratePlanId,
        @Schema(example = "1") Long roomTypeId,
        @Schema(example = "2026-12-24") LocalDate date,
        @Schema(example = "260.00") BigDecimal amount) {
}
