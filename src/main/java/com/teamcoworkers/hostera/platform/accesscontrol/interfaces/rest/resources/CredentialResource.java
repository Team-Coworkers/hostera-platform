package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** An RFID credential of a property. */
@Schema(name = "Credential")
public record CredentialResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        @Schema(example = "8F2A") String cardId,
        @Schema(example = "guest-key-card") String type,
        @Schema(example = "active", allowableValues = {"scheduled", "active", "expired", "revoked"}) String status,
        @Schema(example = "Elena Ferrer") String holderName,
        @Schema(example = "3") Long bookingId,
        @Schema(example = "BKG-1032") String bookingCode,
        @Schema(example = "6") Long roomId,
        Long staffMemberId,
        @Schema(example = "all-rooms") String scope,
        Instant validFrom,
        Instant validUntil,
        Instant issuedAt,
        @Schema(example = "4") Long issuedBy,
        Instant revokedAt,
        Long revokedBy,
        @Schema(example = "lost-card") String revocationReason,
        String revocationNote) {
}
