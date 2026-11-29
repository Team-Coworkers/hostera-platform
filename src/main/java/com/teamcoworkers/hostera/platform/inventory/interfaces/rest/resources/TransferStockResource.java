package com.teamcoworkers.hostera.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(name = "TransferStockRequest", description = "Stock of an inventory item to move between two storage locations of the property")
public record TransferStockResource(
        @NotNull @Positive @Schema(example = "1") Long inventoryItemId,
        @NotNull @Positive @Schema(description = "Storage location the stock leaves", example = "1") Long fromLocationId,
        @NotNull @Positive @Schema(description = "Storage location the stock enters", example = "3") Long toLocationId,
        @NotNull @Positive @Schema(example = "10") BigDecimal quantity,
        @Size(max = 500) @Schema(example = "Restock of the floor 3 closet") String note,
        @Size(max = 120) @Schema(description = "Person who moved the stock", example = "Rosa Pérez") String operator) {
}
