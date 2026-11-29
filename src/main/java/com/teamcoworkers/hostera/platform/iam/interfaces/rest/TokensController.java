package com.teamcoworkers.hostera.platform.iam.interfaces.rest;

import com.teamcoworkers.hostera.platform.iam.application.commandservices.UserCommandService;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.SignInResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Former sign-in endpoint, kept so the clients of the first releases keep working. New clients use
 * {@code POST /api/v1/authentication/sign-in}.
 */
@RestController
@RequestMapping(value = "/api/v1/tokens", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication")
public class TokensController {
    private final AuthenticationController authenticationController;

    public TokensController(UserCommandService userCommandService) {
        this.authenticationController = new AuthenticationController(userCommandService);
    }

    @PostMapping
    @Operation(summary = "Sign in (deprecated)", description = "Same as POST /api/v1/authentication/sign-in.", deprecated = true)
    public ResponseEntity<?> generateToken(@RequestBody SignInResource signInResource) {
        return authenticationController.signIn(signInResource);
    }
}
