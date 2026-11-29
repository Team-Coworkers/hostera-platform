package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;

/** Encodes the credential of a staff member. */
@Schema(name = "IssueStaffCredential")
public record IssueStaffCredentialResource(
        @NotNull @Positive @Schema(example = "2") Long staffMemberId,
        @NotBlank @Schema(example = "all-rooms", allowableValues = {"service-areas", "all-rooms", "all-areas"}) String scope,
        @NotNull Instant validFrom,
        Instant validUntil,
        @NotBlank @Schema(example = "A1C3") String cardId,
        @NotNull @Positive @Schema(example = "1") Long issuedBy) {
}
