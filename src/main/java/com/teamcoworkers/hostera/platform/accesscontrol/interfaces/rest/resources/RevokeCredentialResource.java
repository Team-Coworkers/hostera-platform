package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Revokes a credential; the other reason needs a note. */
@Schema(name = "RevokeCredential")
public record RevokeCredentialResource(
        @NotBlank @Schema(example = "lost-card", allowableValues = {"lost-card", "damaged-card", "security-risk", "staff-left", "other"}) String reason,
        @Size(max = 240) String note,
        @NotNull @Positive @Schema(example = "4") Long operatorId) {
}
