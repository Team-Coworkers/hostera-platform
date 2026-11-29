package com.teamcoworkers.hostera.platform.communications.interfaces.rest;

import com.teamcoworkers.hostera.platform.communications.application.commandservices.GuestMessageCommandService;
import com.teamcoworkers.hostera.platform.communications.application.queries.GetAllGuestMessagesByBookingIdQuery;
import com.teamcoworkers.hostera.platform.communications.application.queryservices.GuestMessageQueryService;
import com.teamcoworkers.hostera.platform.communications.interfaces.rest.resources.GuestMessageResource;
import com.teamcoworkers.hostera.platform.communications.interfaces.rest.resources.RecordGuestMessageResource;
import com.teamcoworkers.hostera.platform.communications.interfaces.rest.transform.GuestMessageResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ContextResponses;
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

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/bookings/{bookingId}/messages", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Guest messages", description = "Messages to the guests of the bookings, recorded without sending emails")
public class BookingMessagesController {
    private final GuestMessageCommandService commandService;
    private final GuestMessageQueryService queryService;

    public BookingMessagesController(GuestMessageCommandService commandService, GuestMessageQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the messages of a booking", description = "The newest first.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Messages retrieved"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound")})
    public ResponseEntity<List<GuestMessageResource>> getAll(@PathVariable @Parameter(example = "23") Long bookingId) {
        return ResponseEntity.ok(queryService.handle(new GetAllGuestMessagesByBookingIdQuery(bookingId)).stream()
                .map(GuestMessageResourceAssembler::toResource).toList());
    }

    @PostMapping
    @Operation(summary = "Record a message to the guest",
            description = "Writes the template in English or Spanish with the data of the booking and records it; no email is sent. "
                    + "booking-confirmation applies to a confirmed booking, and arrival-reminder to a pending or confirmed booking "
                    + "that arrives today or later. Without a language, the message uses the preferred language of the booking.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Message recorded"),
            @ApiResponse(responseCode = "400", description = "InvalidInput, UnknownTemplate or UnsupportedLanguage"),
            @ApiResponse(responseCode = "404", description = "BookingNotFound"),
            @ApiResponse(responseCode = "409", description = "TemplateNotApplicable")})
    public ResponseEntity<?> record(@PathVariable @Parameter(example = "23") Long bookingId,
                                    @Valid @RequestBody RecordGuestMessageResource resource) {
        return ContextResponses.fromResult(commandService.handle(GuestMessageResourceAssembler.toCommand(bookingId, resource)),
                GuestMessageResourceAssembler::toResource, HttpStatus.CREATED);
    }
}
