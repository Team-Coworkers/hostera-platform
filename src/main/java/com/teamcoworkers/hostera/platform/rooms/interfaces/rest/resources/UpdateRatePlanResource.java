package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Changes the conditions of a rate plan, or deactivates it. */
@Schema(name = "UpdateRatePlan")
public record UpdateRatePlanResource(
        @NotBlank @Size(max = 80) @Schema(example = "Flexible") String name,
        @Schema(example = "true") boolean refundable,
        @Size(max = 500) @Schema(example = "Free cancellation until 24 hours before arrival") String cancellationPolicy,
        @NotEmpty @Schema(example = "[\"room-only\"]", description = "room-only, breakfast-included, half-board or full-board") List<String> includedServices,
        @NotNull @Schema(example = "[]", description = "An empty list sells every room type") List<Long> roomTypeIds,
        @NotBlank @Schema(example = "active", allowableValues = {"active", "inactive"}) String status) {
}
