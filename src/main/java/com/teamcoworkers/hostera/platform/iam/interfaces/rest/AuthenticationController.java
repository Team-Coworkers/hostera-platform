package com.teamcoworkers.hostera.platform.iam.interfaces.rest;

import com.teamcoworkers.hostera.platform.iam.application.commandservices.UserCommandService;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.AuthenticatedUserResource;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.SignInResource;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.SignUpResource;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.UserResource;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform.AuthenticatedUserResourceFromEntityAssembler;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform.SignInCommandFromResourceAssembler;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform.SignUpCommandFromResourceAssembler;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ContextResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Signs users in and up. Both endpoints are public. */
@RestController
@RequestMapping(value = "/api/v1/authentication", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication", description = "Sign in and sign up")
public class AuthenticationController {
    private final UserCommandService userCommandService;

    public AuthenticationController(UserCommandService userCommandService) {
        this.userCommandService = userCommandService;
    }

    @PostMapping("/sign-in")
    @Operation(summary = "Sign in", description = "Checks the credentials and returns the user with a JWT bearer token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Signed in",
                    content = @Content(schema = @Schema(implementation = AuthenticatedUserResource.class))),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "401", description = "InvalidCredentials")})
    public ResponseEntity<?> signIn(@RequestBody SignInResource resource) {
        return ContextResponses.ok(userCommandService.handle(SignInCommandFromResourceAssembler.toCommandFromResource(resource)),
                signIn -> AuthenticatedUserResourceFromEntityAssembler.toResourceFromEntity(signIn.getLeft(), signIn.getRight()));
    }

    @PostMapping("/sign-up")
    @Operation(summary = "Sign up",
            description = "Registers a user that starts a new organization as its operations manager.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered",
                    content = @Content(schema = @Schema(implementation = UserResource.class))),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "409", description = "UsernameAlreadyTaken")})
    public ResponseEntity<?> signUp(@Valid @RequestBody SignUpResource resource) {
        return ContextResponses.fromResult(userCommandService.handle(SignUpCommandFromResourceAssembler.toCommandFromResource(resource)),
                UserResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

}
