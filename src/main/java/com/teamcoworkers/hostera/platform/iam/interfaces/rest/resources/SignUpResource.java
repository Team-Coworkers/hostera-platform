package com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources;

import com.teamcoworkers.hostera.platform.iam.application.commands.SignUpCommand;
import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Public registration. The request has no role: a user who signs up starts a new organization and
 * is always its operations manager.
 */
@Schema(name = "SignUpRequest", description = "Registers a user that starts a new organization")
public record SignUpResource(
        @Schema(example = "maria.quispe") @NotBlank @Size(max = User.USERNAME_MAX_LENGTH) String username,
        @Schema(example = "HosteraDemo2026", minLength = 8, maxLength = 64)
        @NotBlank @Size(min = SignUpCommand.PASSWORD_MIN_LENGTH, max = SignUpCommand.PASSWORD_MAX_LENGTH) String password,
        @Schema(example = "María Quispe", minLength = 2, maxLength = 100)
        @NotBlank @Size(min = User.FULL_NAME_MIN_LENGTH, max = User.FULL_NAME_MAX_LENGTH) String fullName) {
}
