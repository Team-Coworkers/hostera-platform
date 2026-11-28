package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RoomTypeCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllRoomTypesByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RoomTypeQueryService;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.CreateRoomTypeResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RoomTypeResource;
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
@RequestMapping(value = "/api/v1/properties/{propertyId}/room-types", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Room types", description = "Kinds of room that a property sells")
public class PropertyRoomTypesController {
    private final RoomTypeCommandService commandService;
    private final RoomTypeQueryService queryService;

    public PropertyRoomTypesController(RoomTypeCommandService commandService, RoomTypeQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the room types of a property")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Room types retrieved"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound")})
    public ResponseEntity<List<RoomTypeResource>> getAll(@PathVariable @Parameter(example = "1") Long propertyId) {
        return ResponseEntity.ok(queryService.handle(new GetAllRoomTypesByPropertyIdQuery(propertyId)).stream()
                .map(RoomsResourceAssembler::toResource).toList());
    }

    @PostMapping
    @Operation(summary = "Create a room type")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Room type created"),
            @ApiResponse(responseCode = "400", description = "InvalidInput"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound"),
            @ApiResponse(responseCode = "409", description = "DuplicateRoomTypeName")})
    public ResponseEntity<?> create(@PathVariable Long propertyId, @Valid @RequestBody CreateRoomTypeResource resource) {
        return ContextResponses.fromResult(commandService.handle(RoomsCommandAssembler.toCommand(propertyId, resource)),
                RoomsResourceAssembler::toResource, HttpStatus.CREATED);
    }
}
