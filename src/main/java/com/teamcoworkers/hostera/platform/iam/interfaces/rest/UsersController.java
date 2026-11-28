package com.teamcoworkers.hostera.platform.iam.interfaces.rest;

import com.teamcoworkers.hostera.platform.iam.application.commandservices.UserCommandService;
import com.teamcoworkers.hostera.platform.iam.application.errors.IamError;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetAllUsersByOrganizationIdQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetAllUsersQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetUserByIdQuery;
import com.teamcoworkers.hostera.platform.iam.application.queryservices.UserQueryService;
import com.teamcoworkers.hostera.platform.iam.interfaces.acl.AuthenticatedUserAccessor;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.SignUpResource;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.UserResource;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform.SignUpCommandFromResourceAssembler;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ContextResponses;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ProblemDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/** Users of the organization of the signed-in user. */
@RestController
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Users", description = "Users of the organization")
public class UsersController {
    private final UserQueryService userQueryService;
    private final UserCommandService userCommandService;
    private final AuthenticatedUserAccessor authenticatedUserAccessor;

    public UsersController(UserQueryService userQueryService, UserCommandService userCommandService,
                           AuthenticatedUserAccessor authenticatedUserAccessor) {
        this.userQueryService = userQueryService;
        this.userCommandService = userCommandService;
        this.authenticatedUserAccessor = authenticatedUserAccessor;
    }

    /** Former sign-up endpoint, kept for the clients of the first releases. */
    @PostMapping
    @Operation(summary = "Sign up (deprecated)", description = "Same as POST /api/v1/authentication/sign-up.", deprecated = true)
    public ResponseEntity<?> createUser(@Valid @RequestBody SignUpResource signUpResource) {
        return ContextResponses.fromResult(userCommandService.handle(SignUpCommandFromResourceAssembler.toCommandFromResource(signUpResource)),
                UserResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List the users", description = "Users of the organization of the signed-in user, ordered by id.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users retrieved"),
            @ApiResponse(responseCode = "401", description = "AuthenticationRequired")})
    public ResponseEntity<List<UserResource>> getAllUsers() {
        var user = authenticatedUserAccessor.authenticatedUser();
        var users = user.isPresent()
                ? userQueryService.handle(new GetAllUsersByOrganizationIdQuery(user.get().organizationId()))
                : userQueryService.handle(new GetAllUsersQuery());
        return ResponseEntity.ok(users.stream().map(UserResourceFromEntityAssembler::toResourceFromEntity).toList());
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get a user by id", description = "A user of another organization is reported as missing.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "401", description = "AuthenticationRequired"),
            @ApiResponse(responseCode = "404", description = "UserNotFound")})
    public ResponseEntity<?> getUserById(@PathVariable @Parameter(example = "1") Long userId) {
        var signedIn = authenticatedUserAccessor.authenticatedUser();
        return userQueryService.handle(new GetUserByIdQuery(userId))
                .filter(user -> signedIn.isEmpty() || Objects.equals(user.getOrganizationId(), signedIn.get().organizationId()))
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(UserResourceFromEntityAssembler.toResourceFromEntity(user)))
                .orElseGet(() -> ProblemDetails.toResponse(IamError.USER_NOT_FOUND));
    }
}
