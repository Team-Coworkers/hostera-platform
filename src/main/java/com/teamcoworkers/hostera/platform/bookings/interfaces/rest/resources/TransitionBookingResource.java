package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Moves a booking to another status. */
@Schema(name = "TransitionBooking")
public record TransitionBookingResource(
        @NotBlank @Schema(example = "confirmed", allowableValues = {"confirmed", "cancelled", "no-show", "pending"}) String status,
        @NotNull @Positive @Schema(example = "4", description = "Staff member who makes the change") Long operatorId,
        @Schema(example = "guest-request", allowableValues = {"guest-request", "change-of-plans", "duplicate-booking", "property-unable", "other"}) String cancellationReason,
        @Size(max = 500) String cancellationNote) {
}
