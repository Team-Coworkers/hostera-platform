package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

/** A payment of a booking. */
@Schema(name = "Payment")
public record PaymentResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        @Schema(example = "2") Long bookingId,
        @Schema(example = "255.00") BigDecimal amount,
        @Schema(example = "card-terminal") String method,
        Instant paidAt,
        @Schema(example = "POS-470075") String reference,
        @Schema(example = "4") Long recordedBy) {
}
