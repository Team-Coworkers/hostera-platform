package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueStaffCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices.CredentialCommandService;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetAllCredentialsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices.CredentialQueryService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.StaffScope;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.CredentialResource;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.IssueGuestKeyCardsResource;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.IssueStaffCredentialResource;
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

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/rfid-credentials", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "RFID credentials", description = "Guest key cards and staff credentials")
public class PropertyCredentialsController {
    private final CredentialCommandService commandService;
    private final CredentialQueryService queryService;
    private final PropertyClock propertyClock;

    public PropertyCredentialsController(CredentialCommandService commandService, CredentialQueryService queryService,
                                         PropertyClock propertyClock) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.propertyClock = propertyClock;
    }

    @GetMapping
    @Operation(summary = "List the credentials of a property", description = "The newest first, each with its status now.")
    @ApiResponse(responseCode = "200", description = "Credentials retrieved")
    public ResponseEntity<List<CredentialResource>> getAll(@PathVariable @Parameter(example = "1") Long propertyId) {
        var now = propertyClock.now();
        return ResponseEntity.ok(queryService.handle(new GetAllCredentialsByPropertyIdQuery(propertyId)).stream()
                .map(credential -> AccessControlResourceAssembler.toResource(credential, now)).toList());
    }

    @PostMapping("/encode/guest-key-cards")
    @Operation(summary = "Encode the key cards of a booking", description = "Every card opens the room of the booking until the end of the validity. Either every card is issued or none.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Key cards issued"),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "409", description = "DuplicateCardId")})
    public ResponseEntity<?> issueGuestKeyCards(@PathVariable Long propertyId, @Valid @RequestBody IssueGuestKeyCardsResource resource) {
        var command = new IssueGuestKeyCardsCommand(propertyId, resource.bookingId(), resource.bookingCode(), resource.roomId(),
                resource.holderName(), new ValidityPeriod(resource.validFrom(), resource.validUntil()),
                resource.cardIds().stream().map(CardId::new).toList(), resource.issuedBy());
        var now = propertyClock.now();
        return ContextResponses.fromResult(commandService.handle(command),
                keyCards -> keyCards.stream().map(keyCard -> AccessControlResourceAssembler.toResource(keyCard, now)).toList(),
                HttpStatus.CREATED);
    }

    @PostMapping("/encode/staff-credential")
    @Operation(summary = "Encode the credential of a staff member", description = "A staff member holds one usable credential at most.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Credential issued"),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "404", description = "StaffMemberNotFound"),
            @ApiResponse(responseCode = "409", description = "StaffCredentialExists or DuplicateCardId")})
    public ResponseEntity<?> issueStaffCredential(@PathVariable Long propertyId, @Valid @RequestBody IssueStaffCredentialResource resource) {
        var command = new IssueStaffCredentialCommand(propertyId, resource.staffMemberId(), StaffScope.fromValue(resource.scope()),
                new ValidityPeriod(resource.validFrom(), resource.validUntil()), new CardId(resource.cardId()), resource.issuedBy());
        var now = propertyClock.now();
        return ContextResponses.fromResult(commandService.handle(command),
                credential -> AccessControlResourceAssembler.toResource(credential, now), HttpStatus.CREATED);
    }
}
