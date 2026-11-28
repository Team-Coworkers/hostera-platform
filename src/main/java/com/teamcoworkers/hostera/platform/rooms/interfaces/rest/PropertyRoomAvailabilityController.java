package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomAvailabilityByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RoomQueryService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DayStatus;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RoomAvailabilityResource;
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
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/room-availability", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rooms")
public class PropertyRoomAvailabilityController {
    private final RoomQueryService queryService;

    public PropertyRoomAvailabilityController(RoomQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Get the availability calendar of a property",
            description = "Status of each room on the 7 days from startDate: booked or occupied when a booking holds it, "
                    + "otherwise its operational status or available. The optional status keeps the rooms with that status on startDate.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Availability retrieved"),
            @ApiResponse(responseCode = "400", description = "InvalidInput")})
    public ResponseEntity<List<RoomAvailabilityResource>> get(@PathVariable Long propertyId,
                                                              @RequestParam @Parameter(example = "2026-12-01") LocalDate startDate,
                                                              @RequestParam(required = false) @Parameter(example = "available") String status) {
        var dayStatus = status == null || status.isBlank() ? null : DayStatus.fromValue(status);
        return ResponseEntity.ok(queryService.handle(new GetRoomAvailabilityByPropertyIdQuery(propertyId, startDate, dayStatus)).stream()
                .map(RoomsResourceAssembler::toResource).toList());
    }
}
