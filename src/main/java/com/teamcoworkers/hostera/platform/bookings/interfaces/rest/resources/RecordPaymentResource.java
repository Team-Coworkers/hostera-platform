package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

/** Records a payment of a booking. */
@Schema(name = "RecordPayment")
public record RecordPaymentResource(
        @NotNull @Schema(example = "100.00") BigDecimal amount,
        @NotBlank @Schema(example = "cash", allowableValues = {"cash", "card-terminal", "bank-transfer", "other"}) String method,
        Instant paidAt,
        @Size(max = 80) @Schema(example = "POS-470075") String reference,
        @NotNull @Positive @Schema(example = "4") Long recordedBy) {
}
