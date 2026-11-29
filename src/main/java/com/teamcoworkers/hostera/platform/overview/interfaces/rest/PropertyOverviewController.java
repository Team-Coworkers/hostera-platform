package com.teamcoworkers.hostera.platform.overview.interfaces.rest;

import com.teamcoworkers.hostera.platform.overview.application.queries.GetPropertyOverviewQuery;
import com.teamcoworkers.hostera.platform.overview.application.queryservices.OverviewQueryService;
import com.teamcoworkers.hostera.platform.overview.interfaces.rest.transform.PropertyOverviewResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ContextResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/overview", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Overview", description = "Read-only figures of a property computed from its bookings, payments and rooms")
public class PropertyOverviewController {
    private final OverviewQueryService queryService;

    public PropertyOverviewController(OverviewQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Get the overview of a property",
            description = "Revenue per room (payments received in the period) and occupancy (room nights sold over room nights available) "
                    + "from the from date to the to date, both included, plus the arrivals and the rooms by status of today. "
                    + "Days follow the time zone of the properties (America/Lima). Without dates the period is the last 7 days up to today; "
                    + "a period covers at most 366 days.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Overview computed"),
            @ApiResponse(responseCode = "400", description = "InvalidPeriod or InvalidInput"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound")})
    public ResponseEntity<?> get(@PathVariable @Parameter(example = "1") Long propertyId,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                 @Parameter(example = "2026-11-01") LocalDate from,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                 @Parameter(example = "2026-11-30") LocalDate to) {
        return ContextResponses.ok(queryService.handle(new GetPropertyOverviewQuery(propertyId, from, to)),
                PropertyOverviewResourceAssembler::toResource);
    }
}
