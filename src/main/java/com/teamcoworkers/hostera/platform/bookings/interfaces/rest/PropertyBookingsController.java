package com.teamcoworkers.hostera.platform.bookings.interfaces.rest;

import com.teamcoworkers.hostera.platform.bookings.application.commands.CreateBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.BookingCommandService;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllBookingsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetPaidAmountsByBookingIdsQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queryservices.BookingQueryService;
import com.teamcoworkers.hostera.platform.bookings.application.queryservices.PaymentQueryService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.queries.BookingCriteria;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.BookingResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.CreateBookingResource;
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

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/bookings", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Bookings", description = "Guest stays from the request to the check-out")
public class PropertyBookingsController {
    /** Largest page of bookings. */
    public static final int MAX_PAGE_SIZE = 200;

    private final BookingCommandService commandService;
    private final BookingQueryService queryService;
    private final PaymentQueryService paymentQueryService;
    private final BookingResponses bookingResponses;

    public PropertyBookingsController(BookingCommandService commandService, BookingQueryService queryService,
                                      PaymentQueryService paymentQueryService, BookingResponses bookingResponses) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.paymentQueryService = paymentQueryService;
        this.bookingResponses = bookingResponses;
    }

    @GetMapping
    @Operation(summary = "List the bookings of a property",
            description = "By check-in date and code. A stay matches from when it leaves after it, and to when it arrives on or before it; "
                    + "search looks in the guest name and the code. Without page every booking is returned. X-Total-Count has the number of matching bookings.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Bookings retrieved"),
            @ApiResponse(responseCode = "400", description = "InvalidInput")})
    public ResponseEntity<List<BookingResource>> getAll(@PathVariable Long propertyId,
                                                        @RequestParam(required = false) @Parameter(example = "confirmed") String status,
                                                        @RequestParam(required = false) Long roomId,
                                                        @RequestParam(required = false) LocalDate from,
                                                        @RequestParam(required = false) LocalDate to,
                                                        @RequestParam(required = false) String search,
                                                        @RequestParam(required = false) Integer page,
                                                        @RequestParam(defaultValue = "50") int pageSize) {
        if (page != null && page < 1) throw new IllegalArgumentException("The page must be 1 or greater");
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) throw new IllegalArgumentException("The page size must be between 1 and %d".formatted(MAX_PAGE_SIZE));
        if (from != null && to != null && from.isAfter(to)) throw new IllegalArgumentException("The start of the search must not be after its end");
        var criteria = new BookingCriteria(propertyId, status == null || status.isBlank() ? null : BookingStatus.fromValue(status),
                roomId, from, to, search);
        var bookingPage = queryService.handle(new GetAllBookingsByPropertyIdQuery(criteria, page, pageSize));
        var paid = paymentQueryService.handle(new GetPaidAmountsByBookingIdsQuery(bookingPage.bookings().stream().map(booking -> booking.getId()).toList()));
        return ResponseEntity.ok().header("X-Total-Count", String.valueOf(bookingPage.totalCount()))
                .body(bookingPage.bookings().stream()
                        .map(booking -> BookingsResourceAssembler.toResource(booking, paid.getOrDefault(booking.getId(), BigDecimal.ZERO))).toList());
    }

    @PostMapping
    @Operation(summary = "Create a booking", description = "A pending booking priced from the daily rates of its rate plan. The guest receives the confirmation by email.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Booking created"),
            @ApiResponse(responseCode = "400", description = "InvalidInput, InvalidStayDates, RoomNotInRoomType, RatePlanNotForRoomType or OverCapacity"),
            @ApiResponse(responseCode = "404", description = "RoomNotFound, RoomTypeNotFound or RatePlanNotFound"),
            @ApiResponse(responseCode = "409", description = "RoomUnavailable, InactiveRoomType or InactiveRatePlan")})
    public ResponseEntity<?> create(@PathVariable Long propertyId, @Valid @RequestBody CreateBookingResource resource) {
        var stay = BookingsResourceAssembler.toStay(resource.checkInDate(), resource.checkOutDate(), resource.guests(),
                resource.roomTypeId(), resource.roomId(), resource.ratePlanId());
        if (stay == null) return ProblemDetails.toResponse(BookingError.INVALID_STAY_DATES);
        var result = commandService.handle(new CreateBookingCommand(propertyId, BookingsResourceAssembler.toGuest(resource), stay,
                resource.guestRequest(), true));
        var response = bookingResponses.respond(result, booking -> booking,
                booking -> BookingsResourceAssembler.toResource(booking, BigDecimal.ZERO), HttpStatus.CREATED);
        if (response.getStatusCode() == HttpStatus.CREATED && response.getBody() instanceof BookingResource created)
            return ResponseEntity.created(URI.create("/api/v1/bookings/" + created.id())).headers(response.getHeaders()).body(created);
        return response;
    }
}
