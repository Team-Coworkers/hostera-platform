package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

/** Encodes the key cards of a checked-in booking. */
@Schema(name = "IssueGuestKeyCards")
public record IssueGuestKeyCardsResource(
        @NotNull @Positive @Schema(example = "3") Long bookingId,
        @NotBlank @Size(max = 20) @Schema(example = "BKG-1032") String bookingCode,
        @NotNull @Positive @Schema(example = "6") Long roomId,
        @NotBlank @Size(max = 80) @Schema(example = "Elena Ferrer") String holderName,
        @NotNull Instant validFrom,
        @NotNull Instant validUntil,
        @NotEmpty @Schema(example = "[\"8F2A\", \"8F2B\"]") List<String> cardIds,
        @NotNull @Positive @Schema(example = "4", description = "Staff member who encodes the cards") Long issuedBy) {
}
