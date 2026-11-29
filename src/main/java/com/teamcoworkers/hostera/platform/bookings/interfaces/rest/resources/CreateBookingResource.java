package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Creates a pending booking; the total comes from the daily rates of the rate plan. */
@Schema(name = "CreateBooking")
public record CreateBookingResource(
        @NotBlank @Size(max = 120) @Schema(example = "Adriana Torres") String guestName,
        @NotBlank @Size(max = 120) @Schema(example = "adriana.torres@example.com") String guestEmail,
        @Size(max = 30) @Schema(example = "+51 910 100 200") String guestPhone,
        @NotBlank @Schema(example = "es", allowableValues = {"es", "en"}) String preferredLanguage,
        @NotNull @Schema(example = "2026-12-04") LocalDate checkInDate,
        @NotNull @Schema(example = "2026-12-06") LocalDate checkOutDate,
        @NotNull @Min(1) @Max(12) @Schema(example = "2") Integer guests,
        @NotNull @Positive @Schema(example = "1") Long roomTypeId,
        @NotNull @Positive @Schema(example = "12") Long roomId,
        @NotNull @Positive @Schema(example = "1") Long ratePlanId,
        @Size(max = 500) String guestRequest) {
}
