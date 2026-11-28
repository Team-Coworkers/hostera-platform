package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** A card presented at a reader. */
@Schema(name = "AccessEvent")
public record AccessEventResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        Instant occurredAt,
        @Schema(example = "7") Long credentialId,
        @Schema(example = "3B08") String cardId,
        @Schema(example = "Emily Carter") String holderName,
        @Schema(example = "guest") String holderType,
        @Schema(example = "room-door") String accessPoint,
        @Schema(example = "16") Long roomId,
        @Schema(example = "denied") String result,
        @Schema(example = "revoked") String denialReason) {
}
