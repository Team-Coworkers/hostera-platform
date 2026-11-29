package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.commands.DeleteRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RoomTypeCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomTypeByIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RoomTypeQueryService;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.UpdateRoomTypeResource;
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
@RequestMapping(value = "/api/v1/room-types/{roomTypeId}", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Room types")
public class RoomTypesController {
    private final RoomTypeCommandService commandService;
    private final RoomTypeQueryService queryService;

    public RoomTypesController(RoomTypeCommandService commandService, RoomTypeQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Get a room type")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Room type found"),
            @ApiResponse(responseCode = "404", description = "RoomTypeNotFound")})
    public ResponseEntity<?> getById(@PathVariable @Parameter(example = "1") Long roomTypeId) {
        return queryService.handle(new GetRoomTypeByIdQuery(roomTypeId))
                .<ResponseEntity<?>>map(roomType -> ResponseEntity.ok(RoomsResourceAssembler.toResource(roomType)))
                .orElseGet(() -> ProblemDetails.toResponse(RoomError.ROOM_TYPE_NOT_FOUND));
    }

    @PutMapping
    @Operation(summary = "Update a room type", description = "An inactive room type keeps its rooms but takes no new ones.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Room type updated"),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "404", description = "RoomTypeNotFound"),
            @ApiResponse(responseCode = "409", description = "DuplicateRoomTypeName")})
    public ResponseEntity<?> update(@PathVariable Long roomTypeId, @Valid @RequestBody UpdateRoomTypeResource resource) {
        return ContextResponses.ok(commandService.handle(RoomsCommandAssembler.toCommand(roomTypeId, resource)), RoomsResourceAssembler::toResource);
    }

    @DeleteMapping
    @Operation(summary = "Delete a room type", description = "Only a room type that no room and no rate plan uses.")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Room type deleted"),
            @ApiResponse(responseCode = "404", description = "RoomTypeNotFound"),
            @ApiResponse(responseCode = "409", description = "RoomTypeInUse")})
    public ResponseEntity<?> delete(@PathVariable Long roomTypeId) {
        return ContextResponses.noContent(commandService.handle(new DeleteRoomTypeCommand(roomTypeId)));
    }
}
