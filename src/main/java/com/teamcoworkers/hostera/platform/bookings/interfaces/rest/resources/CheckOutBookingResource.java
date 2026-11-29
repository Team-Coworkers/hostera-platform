package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Checks out a paid booking. */
@Schema(name = "CheckOutBooking")
public record CheckOutBookingResource(
        @NotBlank @Schema(example = "no-issues", allowableValues = {"no-issues", "needs-attention"}) String roomCondition,
        @Size(max = 500) String departureNote,
        @NotNull @Positive @Schema(example = "4") Long operatorId) {
}
