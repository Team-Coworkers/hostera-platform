package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Changes a room type; an inactive type keeps its rooms but takes no new ones. */
@Schema(name = "UpdateRoomType")
public record UpdateRoomTypeResource(
        @NotBlank @Size(max = 80) @Schema(example = "Standard") String name,
        @NotNull @Min(1) @Max(12) @Schema(example = "2") Integer capacity,
        @NotBlank @Size(max = 80) @Schema(example = "1 queen") String bedConfiguration,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) @Schema(example = "180.00") BigDecimal baseNightlyRate,
        @NotBlank @Schema(example = "active", allowableValues = {"active", "inactive"}) String status) {
}
