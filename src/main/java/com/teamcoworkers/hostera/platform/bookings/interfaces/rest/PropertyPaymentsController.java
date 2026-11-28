package com.teamcoworkers.hostera.platform.bookings.interfaces.rest;

import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllPaymentsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queryservices.PaymentQueryService;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.PaymentResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform.BookingsResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ProblemDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/payments", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Payments")
public class PropertyPaymentsController {
    private final PaymentQueryService queryService;

    public PropertyPaymentsController(PaymentQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the payments of a property", description = "The newest first.")
    @ApiResponse(responseCode = "200", description = "Payments retrieved")
    public ResponseEntity<List<PaymentResource>> getAll(@PathVariable @Parameter(example = "1") Long propertyId) {
        return ResponseEntity.ok(queryService.handle(new GetAllPaymentsByPropertyIdQuery(propertyId)).stream()
                .map(BookingsResourceAssembler::toResource).toList());
    }
}
