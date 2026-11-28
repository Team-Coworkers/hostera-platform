package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.errors.RateError;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetDailyRatesByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RatePlanQueryService;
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
@RequestMapping(value = "/api/v1/properties/{propertyId}/daily-rates", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rate plans")
public class PropertyDailyRatesController {
    private final RatePlanQueryService queryService;

    public PropertyDailyRatesController(RatePlanQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the daily rates of a property",
            description = "The optional startDate and endDate limit the nights. Nights without a daily rate use the base nightly rate of the room type.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Daily rates retrieved"),
            @ApiResponse(responseCode = "400", description = "InvalidDateRange")})
    public ResponseEntity<?> getAll(@PathVariable Long propertyId,
                                    @RequestParam(required = false) @Parameter(example = "2026-12-01") LocalDate startDate,
                                    @RequestParam(required = false) @Parameter(example = "2026-12-31") LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) return ProblemDetails.toResponse(RateError.INVALID_DATE_RANGE);
        return ResponseEntity.ok(queryService.handle(new GetDailyRatesByPropertyIdQuery(propertyId, startDate, endDate)).stream()
                .map(RoomsResourceAssembler::toResource).toList());
    }
}
