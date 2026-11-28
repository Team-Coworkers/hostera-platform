package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RatePlanCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RateError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllRatePlansByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RatePlanQueryService;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.CreateRatePlanResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.transform.RoomsCommandAssembler;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.transform.RoomsResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ContextResponses;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ProblemDetails;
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
@RequestMapping(value = "/api/v1/properties/{propertyId}/rate-plans", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rate plans", description = "Conditions and prices under which the properties sell their rooms")
public class PropertyRatePlansController {
    private final RatePlanCommandService commandService;
    private final RatePlanQueryService queryService;
    private final ExternalPropertyService externalPropertyService;

    public PropertyRatePlansController(RatePlanCommandService commandService, RatePlanQueryService queryService,
                                       ExternalPropertyService externalPropertyService) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.externalPropertyService = externalPropertyService;
    }

    @GetMapping
    @Operation(summary = "List the rate plans of a property")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Rate plans retrieved"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound")})
    public ResponseEntity<?> getAll(@PathVariable @Parameter(example = "1") Long propertyId) {
        var currency = externalPropertyService.fetchCurrency(propertyId);
        if (currency.isEmpty()) return ProblemDetails.toResponse(RateError.PROPERTY_NOT_FOUND);
        return ResponseEntity.ok(queryService.handle(new GetAllRatePlansByPropertyIdQuery(propertyId)).stream()
                .map(ratePlan -> RoomsResourceAssembler.toResource(ratePlan, currency.get())).toList());
    }

    @PostMapping
    @Operation(summary = "Create a rate plan",
            description = "A refundable plan needs a cancellation policy, and an empty room type list sells every room type.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Rate plan created"),
            @ApiResponse(responseCode = "400", description = "InvalidInput or UnknownRoomType"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound"),
            @ApiResponse(responseCode = "409", description = "DuplicateRatePlanName")})
    public ResponseEntity<?> create(@PathVariable Long propertyId, @Valid @RequestBody CreateRatePlanResource resource) {
        var currency = externalPropertyService.fetchCurrency(propertyId).orElse("");
        return ContextResponses.fromResult(commandService.handle(RoomsCommandAssembler.toCommand(propertyId, resource)),
                ratePlan -> RoomsResourceAssembler.toResource(ratePlan, currency), HttpStatus.CREATED);
    }
}
