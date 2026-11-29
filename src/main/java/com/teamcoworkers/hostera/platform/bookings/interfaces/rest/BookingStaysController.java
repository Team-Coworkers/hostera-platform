package com.teamcoworkers.hostera.platform.bookings.interfaces.rest;

import com.teamcoworkers.hostera.platform.bookings.application.commands.CheckInBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commands.CheckOutBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.CheckedInStay;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.CheckedOutStay;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.StayCommandService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.DocumentType;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.RoomCondition;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.CheckInBookingResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.CheckOutBookingResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.CheckedInStayResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.CheckedOutStayResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform.BookingETag;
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
public class BookingStaysController {
    private final StayCommandService stayCommandService;
    private final BookingResponses bookingResponses;

    public BookingStaysController(StayCommandService stayCommandService, BookingResponses bookingResponses) {
        this.stayCommandService = stayCommandService;
        this.bookingResponses = bookingResponses;
    }

    @PostMapping("/check-in")
    @Operation(summary = "Check in a booking",
            description = "A confirmed booking on a night of its stay. The identity of the guest must be verified and at least one key card encoded; "
                    + "the key cards open the room until the check-out time of the departure day.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Booking checked in"),
            @ApiResponse(responseCode = "400", description = "InvalidInput, IdentityNotVerified or KeyCardRequired"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound"),
            @ApiResponse(responseCode = "409", description = "InvalidStatusChange, KeyCardsNotIssued or ConcurrencyConflict")})
    public ResponseEntity<?> checkIn(@PathVariable Long bookingId, @Valid @RequestBody CheckInBookingResource resource,
                                     @RequestHeader(value = BookingETag.IF_MATCH_HEADER, required = false) String ifMatch) {
        var command = new CheckInBookingCommand(bookingId, DocumentType.fromValue(resource.documentType()), resource.documentNumber(),
                resource.documentVerified(), resource.keyCardIds(), resource.operatorId(), BookingETag.parseIfMatch(ifMatch));
        return bookingResponses.respond(stayCommandService.handle(command), CheckedInStay::booking,
                stay -> new CheckedInStayResource(bookingResponses.toResource(stay.booking()), stay.keyCardIds()), HttpStatus.OK);
    }

    @PostMapping("/check-out")
    @Operation(summary = "Check out a booking",
            description = "A checked-in booking without a balance due. Its key cards stop opening the room, and the room is marked as needs-cleaning "
                    + "on the departure day unless that day another booking already holds it.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Booking checked out"),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound"),
            @ApiResponse(responseCode = "409", description = "InvalidStatusChange, BalanceDue or ConcurrencyConflict")})
    public ResponseEntity<?> checkOut(@PathVariable Long bookingId, @Valid @RequestBody CheckOutBookingResource resource,
                                      @RequestHeader(value = BookingETag.IF_MATCH_HEADER, required = false) String ifMatch) {
        var command = new CheckOutBookingCommand(bookingId, RoomCondition.fromValue(resource.roomCondition()), resource.departureNote(),
                resource.operatorId(), BookingETag.parseIfMatch(ifMatch));
        return bookingResponses.respond(stayCommandService.handle(command), CheckedOutStay::booking,
                stay -> new CheckedOutStayResource(bookingResponses.toResource(stay.booking()), stay.endedKeyCards(), stay.roomMarkedForCleaning()),
                HttpStatus.OK);
    }
}
