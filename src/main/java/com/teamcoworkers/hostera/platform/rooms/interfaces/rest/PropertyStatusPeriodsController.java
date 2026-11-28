package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllStatusPeriodsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.StatusPeriodQueryService;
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

import java.time.LocalDate;

@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/status-periods", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rooms")
public class PropertyStatusPeriodsController {
    private final StatusPeriodQueryService queryService;

    public PropertyStatusPeriodsController(StatusPeriodQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the status periods of a property", description = "The optional from and to dates keep the periods that overlap them.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Status periods retrieved"),
            @ApiResponse(responseCode = "400", description = "InvalidDateRange")})
    public ResponseEntity<?> getAll(@PathVariable Long propertyId,
                                    @RequestParam(required = false) @Parameter(example = "2026-12-01") LocalDate from,
                                    @RequestParam(required = false) @Parameter(example = "2026-12-31") LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) return ProblemDetails.toResponse(RoomError.INVALID_DATE_RANGE);
        return ResponseEntity.ok(queryService.handle(new GetAllStatusPeriodsByPropertyIdQuery(propertyId, from, to)).stream()
                .map(RoomsResourceAssembler::toResource).toList());
    }
}
