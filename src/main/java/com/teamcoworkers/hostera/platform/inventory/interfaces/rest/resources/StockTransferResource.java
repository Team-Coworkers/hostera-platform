package com.teamcoworkers.hostera.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(name = "StockTransfer", description = "Stock of an inventory item moved between two storage locations of a property")
public record StockTransferResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        @Schema(description = "Shared with the two stock adjustments of the transfer", example = "transfer-6f1c2a4e-1b7d-4c55-9a4f-0c2d3e4f5a6b") String reference,
        @Schema(example = "1") Long inventoryItemId,
        @Schema(example = "Bath towels") String inventoryItemName,
        @Schema(example = "1") Long fromLocationId,
        @Schema(example = "Housekeeping") String fromLocationName,
        @Schema(example = "3") Long toLocationId,
        @Schema(example = "Floor 3 closet") String toLocationName,
        @Schema(example = "10") BigDecimal quantity,
        @Schema(example = "units") String unit,
        @Schema(example = "Restock of the floor 3 closet") String note,
        Instant transferredAt,
        @Schema(example = "Rosa Pérez") String operator) {
}
