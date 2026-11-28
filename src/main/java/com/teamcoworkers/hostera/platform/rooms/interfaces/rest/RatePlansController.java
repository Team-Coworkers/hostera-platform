package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RatePlanCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RateError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRatePlanByIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RatePlanQueryService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RatePlanResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.SetDailyRatesResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.UpdateRatePlanResource;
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
@RequestMapping(value = "/api/v1/rate-plans/{ratePlanId}", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rate plans")
public class RatePlansController {
    private final RatePlanCommandService commandService;
    private final RatePlanQueryService queryService;
    private final ExternalPropertyService externalPropertyService;

    public RatePlansController(RatePlanCommandService commandService, RatePlanQueryService queryService,
                               ExternalPropertyService externalPropertyService) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.externalPropertyService = externalPropertyService;
    }

    @GetMapping
    @Operation(summary = "Get a rate plan")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Rate plan found"),
            @ApiResponse(responseCode = "404", description = "RatePlanNotFound")})
    public ResponseEntity<?> getById(@PathVariable @Parameter(example = "1") Long ratePlanId) {
        return queryService.handle(new GetRatePlanByIdQuery(ratePlanId))
                .<ResponseEntity<?>>map(ratePlan -> ResponseEntity.ok(toResource(ratePlan)))
                .orElseGet(() -> ProblemDetails.toResponse(RateError.RATE_PLAN_NOT_FOUND));
    }

    @PutMapping
    @Operation(summary = "Update a rate plan", description = "A plan is never deleted: it becomes inactive.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Rate plan updated"),
            @ApiResponse(responseCode = "400", description = "InvalidInput or UnknownRoomType"),
            @ApiResponse(responseCode = "404", description = "RatePlanNotFound"),
            @ApiResponse(responseCode = "409", description = "DuplicateRatePlanName")})
    public ResponseEntity<?> update(@PathVariable Long ratePlanId, @Valid @RequestBody UpdateRatePlanResource resource) {
        return ContextResponses.ok(commandService.handle(RoomsCommandAssembler.toCommand(ratePlanId, resource)), this::toResource);
    }

    @PutMapping("/daily-rates")
    @Operation(summary = "Set the daily rates of a room type over a range of nights",
            description = "Prices each night from startDate to endDate, both included, at most 366 nights. Without an amount the "
                    + "daily rates are removed, so the nights cost the base nightly rate again. Returns the daily rates of the range.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Daily rates set"),
            @ApiResponse(responseCode = "400", description = "InvalidInput, InvalidDateRange or UnknownRoomType"),
            @ApiResponse(responseCode = "404", description = "RatePlanNotFound"),
            @ApiResponse(responseCode = "409", description = "RoomTypeNotInRatePlan")})
    public ResponseEntity<?> setDailyRates(@PathVariable Long ratePlanId, @Valid @RequestBody SetDailyRatesResource resource) {
        return ContextResponses.ok(commandService.handle(RoomsCommandAssembler.toCommand(ratePlanId, resource)),
                rates -> rates.stream().map(RoomsResourceAssembler::toResource).toList());
    }

    private RatePlanResource toResource(RatePlan ratePlan) {
        return RoomsResourceAssembler.toResource(ratePlan, externalPropertyService.fetchCurrency(ratePlan.getPropertyId()).orElse(""));
    }
}
