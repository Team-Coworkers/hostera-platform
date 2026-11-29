package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Price of each night of a range for a room type; without an amount the nights cost the base rate again. */
@Schema(name = "SetDailyRates")
public record SetDailyRatesResource(
        @NotNull @Positive @Schema(example = "1") Long roomTypeId,
        @NotNull @Schema(example = "2026-12-24") LocalDate startDate,
        @NotNull @Schema(example = "2026-12-26") LocalDate endDate,
        @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) @Schema(example = "260.00") BigDecimal amount) {
}
