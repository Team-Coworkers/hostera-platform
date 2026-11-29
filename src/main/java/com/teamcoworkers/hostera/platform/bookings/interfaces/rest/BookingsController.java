package com.teamcoworkers.hostera.platform.bookings.interfaces.rest;

import com.teamcoworkers.hostera.platform.bookings.application.commands.TransitionBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commands.UpdateBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.BookingCommandService;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetBookingByIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queryservices.BookingQueryService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.CancellationReason;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.TransitionBookingResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.UpdateBookingResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform.BookingETag;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform.BookingsResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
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

@RestController
@RequestMapping(value = "/api/v1/bookings/{bookingId}", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Bookings")
public class BookingsController {
    private final BookingCommandService commandService;
    private final BookingQueryService queryService;
    private final BookingResponses bookingResponses;
    private final PropertyClock propertyClock;

    public BookingsController(BookingCommandService commandService, BookingQueryService queryService, BookingResponses bookingResponses,
                              PropertyClock propertyClock) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.bookingResponses = bookingResponses;
        this.propertyClock = propertyClock;
    }

    @GetMapping
    @Operation(summary = "Get a booking", description = "The ETag header has the version of the booking, to send back in If-Match.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Booking found"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound")})
    public ResponseEntity<?> getById(@PathVariable @Parameter(example = "1") Long bookingId) {
        return bookingResponses.respond(queryService.handle(new GetBookingByIdQuery(bookingId))
                        .<Result<Booking, BookingError>>map(Result::success).orElse(Result.failure(BookingError.BOOKING_NOT_FOUND)),
                booking -> booking, booking -> bookingResponses.toResource(booking), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "Update a booking", description = "Only a pending or confirmed booking. With If-Match, a booking changed since it was read answers ConcurrencyConflict.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Booking updated"),
            @ApiResponse(responseCode = "400", description = "InvalidInput or InvalidStayDates"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound"),
            @ApiResponse(responseCode = "409", description = "NotEditable, RoomUnavailable or ConcurrencyConflict")})
    public ResponseEntity<?> update(@PathVariable Long bookingId, @Valid @RequestBody UpdateBookingResource resource,
                                    @RequestHeader(value = BookingETag.IF_MATCH_HEADER, required = false) String ifMatch) {
        var stay = BookingsResourceAssembler.toStay(resource.checkInDate(), resource.checkOutDate(), resource.guests(),
                resource.roomTypeId(), resource.roomId(), resource.ratePlanId());
        if (stay == null) return ProblemDetails.toResponse(BookingError.INVALID_STAY_DATES);
        var result = commandService.handle(new UpdateBookingCommand(bookingId, BookingsResourceAssembler.toGuest(resource), stay,
                resource.guestRequest(), BookingETag.parseIfMatch(ifMatch)));
        return bookingResponses.respond(result, booking -> booking, booking -> bookingResponses.toResource(booking), HttpStatus.OK);
    }

    @PostMapping("/transitions")
    @Operation(summary = "Change the status of a booking",
            description = "Confirm a pending booking, cancel a pending or confirmed one, mark a confirmed one as a no-show from its check-in day, "
                    + "or restore a cancelled one to pending until its check-in day. A refused change lists the current status and the allowed ones.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Status changed"),
            @ApiResponse(responseCode = "400", description = "InvalidInput, CancellationReasonRequired or CancellationNoteRequired"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound"),
            @ApiResponse(responseCode = "409", description = "InvalidStatusChange, RoomUnavailable or ConcurrencyConflict")})
    public ResponseEntity<?> transition(@PathVariable Long bookingId, @Valid @RequestBody TransitionBookingResource resource,
                                        @RequestHeader(value = BookingETag.IF_MATCH_HEADER, required = false) String ifMatch) {
        var command = new TransitionBookingCommand(bookingId, BookingStatus.fromValue(resource.status()), resource.operatorId(),
                resource.cancellationReason() == null || resource.cancellationReason().isBlank() ? null
                        : CancellationReason.fromValue(resource.cancellationReason()),
                resource.cancellationNote(), BookingETag.parseIfMatch(ifMatch));
        var result = commandService.handle(command);
        if (result instanceof Result.Failure<Booking, BookingError>(var error) && error == BookingError.INVALID_STATUS_CHANGE) {
            var booking = queryService.handle(new GetBookingByIdQuery(bookingId));
            if (booking.isPresent()) {
                var problem = ProblemDetails.toProblemDetail(error);
                problem.setProperty("currentStatus", booking.get().getStatus().value());
                problem.setProperty("allowedTransitions", booking.get().allowedTransitions(propertyClock.today()).stream()
                        .map(BookingStatus::value).toList());
                return ProblemDetails.toResponse(problem);
            }
        }
        return bookingResponses.respond(result, booking -> booking, booking -> bookingResponses.toResource(booking), HttpStatus.OK);
    }
}
