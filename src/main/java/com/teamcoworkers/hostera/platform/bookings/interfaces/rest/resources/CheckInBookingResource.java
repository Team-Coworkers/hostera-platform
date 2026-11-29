package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Checks in a confirmed booking with the identity of the guest verified and its key cards encoded. */
@Schema(name = "CheckInBooking")
public record CheckInBookingResource(
        @NotBlank @Schema(example = "dni", allowableValues = {"dni", "passport", "foreign-resident-card"}) String documentType,
        @NotBlank @Size(max = 30) @Schema(example = "45871236") String documentNumber,
        @Schema(example = "true") boolean documentVerified,
        @NotNull @Schema(example = "[\"8F2A\"]") List<String> keyCardIds,
        @NotNull @Positive @Schema(example = "4") Long operatorId) {
}
