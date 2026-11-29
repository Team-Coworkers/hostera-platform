package com.teamcoworkers.hostera.platform.bookings.interfaces.rest;

import com.teamcoworkers.hostera.platform.bookings.application.commands.RecordPaymentCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.PaymentCommandService;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.RecordedPayment;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllPaymentsByBookingIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queryservices.PaymentQueryService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PaymentMethod;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.PaymentResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.RecordPaymentResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.RecordedPaymentResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform.BookingETag;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform.BookingsResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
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

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/bookings/{bookingId}/payments", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Payments", description = "Money received for the bookings")
public class BookingPaymentsController {
    public static final String IDEMPOTENCY_KEY_HEADER = "Idempotency-Key";
    public static final String IDEMPOTENT_REPLAYED_HEADER = "Idempotent-Replayed";

    private final PaymentCommandService commandService;
    private final PaymentQueryService queryService;

    public BookingPaymentsController(PaymentCommandService commandService, PaymentQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the payments of a booking", description = "The oldest first.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Payments retrieved"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound")})
    public ResponseEntity<List<PaymentResource>> getAll(@PathVariable @Parameter(example = "2") Long bookingId) {
        return ResponseEntity.ok(queryService.handle(new GetAllPaymentsByBookingIdQuery(bookingId)).stream()
                .map(BookingsResourceAssembler::toResource).toList());
    }

    @PostMapping
    @Operation(summary = "Record a payment",
            description = "A pending, confirmed or checked-in booking takes payments up to its balance due. Send an Idempotency-Key header to make retries safe: "
                    + "a repeated request returns the first payment with Idempotent-Replayed: true. The ETag header has the new version of the booking.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Payment recorded"),
            @ApiResponse(responseCode = "200", description = "Payment already recorded with the same key"),
            @ApiResponse(responseCode = "400", description = "InvalidInput or InvalidPaymentDate"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound"),
            @ApiResponse(responseCode = "409", description = "PaymentsNotAccepted, IdempotencyKeyReused or ConcurrencyConflict"),
            @ApiResponse(responseCode = "422", description = "InvalidPaymentAmount or PaymentExceedsBalance")})
    public ResponseEntity<?> record(@PathVariable Long bookingId, @Valid @RequestBody RecordPaymentResource resource,
                                    @RequestHeader(value = IDEMPOTENCY_KEY_HEADER, required = false) String idempotencyKey,
                                    @RequestHeader(value = BookingETag.IF_MATCH_HEADER, required = false) String ifMatch) {
        var command = new RecordPaymentCommand(bookingId, resource.amount(), PaymentMethod.fromValue(resource.method()), resource.paidAt(),
                resource.reference(), resource.recordedBy(), idempotencyKey, BookingETag.parseIfMatch(ifMatch));
        return switch (commandService.handle(command)) {
            case Result.Success<RecordedPayment, BookingError>(var recorded) -> {
                var body = new RecordedPaymentResource(BookingsResourceAssembler.toResource(recorded.payment()), recorded.balanceDue(),
                        recorded.paymentStatus().value());
                var response = recorded.replay()
                        ? ResponseEntity.ok().header(IDEMPOTENT_REPLAYED_HEADER, "true")
                        : ResponseEntity.created(URI.create("/api/v1/bookings/" + bookingId + "/payments"));
                yield response.header(HttpHeaders.ETAG, BookingETag.toETag(recorded.bookingVersion())).body(body);
            }
            case Result.Failure<RecordedPayment, BookingError>(var error) -> ProblemDetails.toResponse(error);
        };
    }
}
