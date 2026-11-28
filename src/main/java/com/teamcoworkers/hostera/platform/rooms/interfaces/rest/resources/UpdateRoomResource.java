package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Changes the number, room type or floor of a room. */
@Schema(name = "UpdateRoom")
public record UpdateRoomResource(
        @NotBlank @Size(max = 10) @Schema(example = "201") String number,
        @NotNull @Positive @Schema(example = "1") Long roomTypeId,
        @Schema(example = "2") Integer floor) {
}
