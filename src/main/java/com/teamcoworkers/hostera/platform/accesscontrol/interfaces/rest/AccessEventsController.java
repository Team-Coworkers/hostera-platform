package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.RecordAccessEventCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices.AccessEventCommandService;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.AccessEventError;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetAccessEventByIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices.AccessEventQueryService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.RecordAccessEventResource;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.transform.AccessControlResourceAssembler;
import com.teamcoworkers.hostera.platform.organizations.application.errors.OrganizationsError;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyAccessPolicy;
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
@RequestMapping(value = "/api/v1/access-events", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Access events")
public class AccessEventsController {
    private final AccessEventCommandService commandService;
    private final AccessEventQueryService queryService;
    private final PropertyAccessPolicy propertyAccessPolicy;

    public AccessEventsController(AccessEventCommandService commandService, AccessEventQueryService queryService,
                                  PropertyAccessPolicy propertyAccessPolicy) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.propertyAccessPolicy = propertyAccessPolicy;
    }

    @GetMapping("/{accessEventId}")
    @Operation(summary = "Get an access event")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Access event found"),
            @ApiResponse(responseCode = "404", description = "AccessEventNotFound")})
    public ResponseEntity<?> getById(@PathVariable @Parameter(example = "1") Long accessEventId) {
        return queryService.handle(new GetAccessEventByIdQuery(accessEventId))
                .<ResponseEntity<?>>map(event -> ResponseEntity.ok(AccessControlResourceAssembler.toResource(event)))
                .orElseGet(() -> ProblemDetails.toResponse(AccessEventError.ACCESS_EVENT_NOT_FOUND));
    }

    @PostMapping
    @Operation(summary = "Record a card presented at a reader",
            description = "The reader sends its property, the card, its access point and, at a room door, its room. The decision comes from the credential of the card.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Access event recorded"),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "403", description = "AccessPointNotRegistered"),
            @ApiResponse(responseCode = "404", description = "CredentialNotFound or PropertyNotFound")})
    public ResponseEntity<?> record(@Valid @RequestBody RecordAccessEventResource resource) {
        if (!propertyAccessPolicy.canAccessProperty(resource.propertyId())) return ProblemDetails.toResponse(OrganizationsError.PROPERTY_NOT_FOUND);
        AccessPoint accessPoint;
        try {
            accessPoint = AccessPoint.fromValue(resource.accessPoint());
        } catch (IllegalArgumentException exception) {
            return ProblemDetails.toResponse(AccessEventError.ACCESS_POINT_NOT_REGISTERED);
        }
        var command = new RecordAccessEventCommand(resource.propertyId(), new CardId(resource.cardId()), accessPoint,
                resource.roomId(), resource.occurredAt());
        return ContextResponses.fromResult(commandService.handle(command), AccessControlResourceAssembler::toResource, HttpStatus.CREATED);
    }
}
