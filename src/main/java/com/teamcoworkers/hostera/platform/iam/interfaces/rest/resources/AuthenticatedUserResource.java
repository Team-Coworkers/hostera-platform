package com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/** The user who signed in, with the bearer token for the next requests. */
@Schema(name = "AuthenticatedUserResponse", description = "Signed-in user with its JWT bearer token")
public record AuthenticatedUserResource(
        @Schema(example = "1") Long id,
        @Schema(example = "demo.hostera") String username,
        @Schema(example = "Lucía Martín") String fullName,
        @Schema(example = "OperationsManager", allowableValues = {"OperationsManager", "Operator"}) String role,
        @Schema(example = "1") Long organizationId,
        @Schema(example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...") String token) {
}
