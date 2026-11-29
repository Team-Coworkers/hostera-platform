package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Replaces the card of a credential. */
@Schema(name = "ReplaceCredential")
public record ReplaceCredentialResource(
        @NotBlank @Schema(example = "8F2C") String cardId,
        @NotNull @Positive @Schema(example = "4") Long operatorId) {
}
