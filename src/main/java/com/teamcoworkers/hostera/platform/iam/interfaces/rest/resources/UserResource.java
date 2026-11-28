package com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/** A user of the organization of the signed-in user. */
@Schema(name = "UserResponse", description = "User of the organization")
public record UserResource(
        @Schema(example = "1") Long id,
        @Schema(example = "demo.hostera") String username,
        @Schema(example = "1") Long organizationId,
        @Schema(example = "Lucía Martín") String fullName,
        @Schema(example = "OperationsManager", allowableValues = {"OperationsManager", "Operator"}) String role) {
}
