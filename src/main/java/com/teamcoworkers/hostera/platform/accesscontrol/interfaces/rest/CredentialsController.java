package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.ReplaceCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.RevokeCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices.CredentialCommandService;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.CredentialError;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetCredentialByIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices.CredentialQueryService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.RevocationReason;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.ReplaceCredentialResource;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.RevokeCredentialResource;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.transform.AccessControlResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ContextResponses;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ProblemDetails;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/rfid-credentials/{credentialId}", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "RFID credentials")
public class CredentialsController {
    private final CredentialCommandService commandService;
    private final CredentialQueryService queryService;
    private final PropertyClock propertyClock;

    public CredentialsController(CredentialCommandService commandService, CredentialQueryService queryService, PropertyClock propertyClock) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.propertyClock = propertyClock;
    }

    @GetMapping
    @Operation(summary = "Get a credential")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Credential found"),
            @ApiResponse(responseCode = "404", description = "CredentialNotFound")})
    public ResponseEntity<?> getById(@PathVariable @Parameter(example = "1") Long credentialId) {
        var now = propertyClock.now();
        return queryService.handle(new GetCredentialByIdQuery(credentialId))
                .<ResponseEntity<?>>map(credential -> ResponseEntity.ok(AccessControlResourceAssembler.toResource(credential, now)))
                .orElseGet(() -> ProblemDetails.toResponse(CredentialError.CREDENTIAL_NOT_FOUND));
    }

    @PostMapping("/revoke")
    @Operation(summary = "Revoke a credential", description = "Only an active or scheduled credential. The other reason needs a note.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Credential revoked"),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "404", description = "CredentialNotFound"),
            @ApiResponse(responseCode = "409", description = "CredentialNotUsable")})
    public ResponseEntity<?> revoke(@PathVariable Long credentialId, @Valid @RequestBody RevokeCredentialResource resource) {
        var reason = RevocationReason.fromValue(resource.reason());
        if (reason == RevocationReason.REPLACED) throw new IllegalArgumentException("A credential is replaced with POST /replace");
        var now = propertyClock.now();
        return ContextResponses.ok(commandService.handle(new RevokeCredentialCommand(credentialId, reason, resource.note(), resource.operatorId())),
                credential -> AccessControlResourceAssembler.toResource(credential, now));
    }

    @PostMapping("/replace")
    @Operation(summary = "Replace the card of a credential", description = "Revokes the credential as replaced and encodes a new card with the same holder, access and end.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "New credential issued"),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "404", description = "CredentialNotFound"),
            @ApiResponse(responseCode = "409", description = "CredentialNotUsable or DuplicateCardId")})
    public ResponseEntity<?> replace(@PathVariable Long credentialId, @Valid @RequestBody ReplaceCredentialResource resource) {
        var now = propertyClock.now();
        return ContextResponses.fromResult(commandService.handle(new ReplaceCredentialCommand(credentialId, new CardId(resource.cardId()), resource.operatorId())),
                credential -> AccessControlResourceAssembler.toResource(credential, now), HttpStatus.CREATED);
    }
}
