package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** A rate plan of a property. */
@Schema(name = "RatePlan")
public record RatePlanResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        @Schema(example = "Flexible") String name,
        @Schema(example = "PEN") String currency,
        @Schema(example = "true") boolean refundable,
        @Schema(example = "Free cancellation until 24 hours before arrival") String cancellationPolicy,
        @Schema(example = "[\"room-only\"]") List<String> includedServices,
        @Schema(example = "[]") List<Long> roomTypeIds,
        @Schema(example = "active") String status) {
}
