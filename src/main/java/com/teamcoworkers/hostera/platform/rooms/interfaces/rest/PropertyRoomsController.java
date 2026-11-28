package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RoomCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllRoomsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RoomQueryService;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.CreateRoomResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RoomResource;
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

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/rooms", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rooms", description = "Physical rooms of the properties and their status")
public class PropertyRoomsController {
    private final RoomCommandService commandService;
    private final RoomQueryService queryService;

    public PropertyRoomsController(RoomCommandService commandService, RoomQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the rooms of a property")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Rooms retrieved"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound")})
    public ResponseEntity<List<RoomResource>> getAll(@PathVariable @Parameter(example = "1") Long propertyId) {
        return ResponseEntity.ok(queryService.handle(new GetAllRoomsByPropertyIdQuery(propertyId)).stream()
                .map(RoomsResourceAssembler::toResource).toList());
    }

    @PostMapping
    @Operation(summary = "Create a room")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Room created"),
            @ApiResponse(responseCode = "400", description = "InvalidInput or RoomTypeFromAnotherProperty"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound or RoomTypeNotFound"),
            @ApiResponse(responseCode = "409", description = "DuplicateRoomNumber or InactiveRoomType")})
    public ResponseEntity<?> create(@PathVariable Long propertyId, @Valid @RequestBody CreateRoomResource resource) {
        return ContextResponses.fromResult(commandService.handle(RoomsCommandAssembler.toCommand(propertyId, resource)),
                RoomsResourceAssembler::toResource, HttpStatus.CREATED);
    }
}
