package com.teamcoworkers.hostera.platform.inventory.interfaces.rest;

import com.teamcoworkers.hostera.platform.inventory.application.commandservices.StockTransferCommandService;
import com.teamcoworkers.hostera.platform.inventory.application.queries.GetAllStockTransfersByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.inventory.application.queryservices.StockTransferQueryService;
import com.teamcoworkers.hostera.platform.inventory.interfaces.rest.resources.StockTransferResource;
import com.teamcoworkers.hostera.platform.inventory.interfaces.rest.resources.TransferStockResource;
import com.teamcoworkers.hostera.platform.inventory.interfaces.rest.transform.StockTransferResourceAssembler;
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
@RequestMapping(value = "/api/v1/properties/{propertyId}/stock-transfers", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Stock transfers", description = "Stock moved between the storage locations of a property")
public class PropertyStockTransfersController {
    private final StockTransferCommandService commandService;
    private final StockTransferQueryService queryService;

    public PropertyStockTransfersController(StockTransferCommandService commandService, StockTransferQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the stock transfers of a property", description = "The newest first, optionally only those of one inventory item.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Stock transfers retrieved"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound")})
    public ResponseEntity<List<StockTransferResource>> getAll(@PathVariable @Parameter(example = "1") Long propertyId,
                                                              @RequestParam(required = false) @Parameter(example = "1") Long inventoryItemId) {
        return ResponseEntity.ok(queryService.handle(new GetAllStockTransfersByPropertyIdQuery(propertyId, inventoryItemId)).stream()
                .map(StockTransferResourceAssembler::toResource).toList());
    }

    @PostMapping
    @Operation(summary = "Transfer stock between two storage locations",
            description = "The stock of the item leaves the origin and enters the destination, and the item records one adjustment out and one in "
                    + "with the reference of the transfer. The origin must hold the whole quantity: a transfer never leaves negative stock.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Stock transferred"),
            @ApiResponse(responseCode = "400", description = "InvalidInput, SameStorageLocation or InvalidTransferQuantity"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound, InventoryItemNotFound or StorageLocationNotFound"),
            @ApiResponse(responseCode = "422", description = "InsufficientStock")})
    public ResponseEntity<?> transfer(@PathVariable @Parameter(example = "1") Long propertyId,
                                      @Valid @RequestBody TransferStockResource resource) {
        return ContextResponses.fromResult(commandService.handle(StockTransferResourceAssembler.toCommand(propertyId, resource)),
                StockTransferResourceAssembler::toResource, HttpStatus.CREATED);
    }
}
