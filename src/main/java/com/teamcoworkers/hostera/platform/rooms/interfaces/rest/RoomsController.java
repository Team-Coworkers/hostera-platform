package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RoomCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.commandservices.StatusPeriodCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomByIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RoomQueryService;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.SetRoomStatusResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.UpdateRoomResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.transform.RoomsCommandAssembler;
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

@RestController
@RequestMapping(value = "/api/v1/rooms/{roomId}", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rooms")
public class RoomsController {
    private final RoomCommandService commandService;
    private final RoomQueryService queryService;
    private final StatusPeriodCommandService statusPeriodCommandService;

    public RoomsController(RoomCommandService commandService, RoomQueryService queryService,
                           StatusPeriodCommandService statusPeriodCommandService) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.statusPeriodCommandService = statusPeriodCommandService;
    }

    @GetMapping
    @Operation(summary = "Get a room")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Room found"),
            @ApiResponse(responseCode = "404", description = "RoomNotFound")})
    public ResponseEntity<?> getById(@PathVariable @Parameter(example = "1") Long roomId) {
        return queryService.handle(new GetRoomByIdQuery(roomId))
                .<ResponseEntity<?>>map(room -> ResponseEntity.ok(RoomsResourceAssembler.toResource(room)))
                .orElseGet(() -> ProblemDetails.toResponse(RoomError.ROOM_NOT_FOUND));
    }

    @PutMapping
    @Operation(summary = "Update a room")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Room updated"),
            @ApiResponse(responseCode = "400", description = "InvalidInput or RoomTypeFromAnotherProperty"),
            @ApiResponse(responseCode = "404", description = "RoomNotFound or RoomTypeNotFound"),
            @ApiResponse(responseCode = "409", description = "DuplicateRoomNumber or InactiveRoomType")})
    public ResponseEntity<?> update(@PathVariable Long roomId, @Valid @RequestBody UpdateRoomResource resource) {
        return ContextResponses.ok(commandService.handle(RoomsCommandAssembler.toCommand(roomId, resource)), RoomsResourceAssembler::toResource);
    }

    @PutMapping("/status")
    @Operation(summary = "Set the status of a room over a range of days",
            description = "Blocks, takes out of service or marks for cleaning the room from startDate to endDate, both included. "
                    + "The status available clears those days. The periods of the room on those days are trimmed or split. "
                    + "Returns every status period of the room.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Status set"),
            @ApiResponse(responseCode = "400", description = "InvalidInput or InvalidDateRange"),
            @ApiResponse(responseCode = "404", description = "RoomNotFound"),
            @ApiResponse(responseCode = "409", description = "RoomHeldByBooking")})
    public ResponseEntity<?> setStatus(@PathVariable Long roomId, @Valid @RequestBody SetRoomStatusResource resource) {
        return ContextResponses.ok(statusPeriodCommandService.handle(RoomsCommandAssembler.toCommand(roomId, resource)),
                periods -> periods.stream().map(RoomsResourceAssembler::toResource).toList());
    }
}
