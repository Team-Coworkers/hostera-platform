package com.teamcoworkers.hostera.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

@Schema(name = "SaveInventoryItemRequest", description = "Payload to create or update an inventory item")
public record SaveInventoryItemResource(
        @NotNull @Positive @Schema(example = "1") Long propertyId,
        @NotBlank @Schema(example = "Bath towels") String name,
        @NotBlank @Schema(example = "LIN-BT-001") String code,
        @NotBlank @Schema(example = "linen") String category,
        @NotBlank @Pattern(regexp = "units|liters|kilograms") @Schema(example = "units", allowableValues = {"units", "liters", "kilograms"}) String unit,
        @NotNull @Positive @Schema(example = "1") Long primaryLocationId,
        @NotNull @PositiveOrZero @Schema(example = "30") BigDecimal lowStockThreshold,
        @Schema(description = "Stock of the item per storage location") List<StockResource> stocks,
        @Schema(description = "History of stock adjustments; new ones go at the end") List<StockAdjustmentResource> adjustments,
        @PositiveOrZero @Schema(description = "Only when creating: stock the item starts with at its primary location, recorded as an opening adjustment. "
                + "Send it instead of stocks and adjustments.", example = "60") BigDecimal openingQuantity,
        @Size(max = 120) @Schema(description = "Only when creating: person who counted the opening quantity", example = "Rosa Pérez") String operator) {

    public SaveInventoryItemResource(Long propertyId, String name, String code, String category, String unit, Long primaryLocationId,
                                     BigDecimal lowStockThreshold, List<StockResource> stocks, List<StockAdjustmentResource> adjustments) {
        this(propertyId, name, code, category, unit, primaryLocationId, lowStockThreshold, stocks, adjustments, null, null);
    }
}
