package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;

/** A card presented at a reader; a room door reader reports its room. */
@Schema(name = "RecordAccessEvent")
public record RecordAccessEventResource(
        @NotNull @Positive @Schema(example = "1") Long propertyId,
        @NotBlank @Schema(example = "8F2A") String cardId,
        @NotBlank @Schema(example = "room-door") String accessPoint,
        @Positive @Schema(example = "6") Long roomId,
        Instant occurredAt) {
}
