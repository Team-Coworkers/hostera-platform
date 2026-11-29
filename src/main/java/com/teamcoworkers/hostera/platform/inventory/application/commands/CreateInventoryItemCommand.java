package com.teamcoworkers.hostera.platform.inventory.application.commands;

import java.math.BigDecimal;
import java.util.List;

/**
 * Creates an inventory item.
 *
 * @param openingQuantity when given, the stock the item starts with at its primary location; the item
 *                        then records one opening adjustment and must not receive stocks or adjustments
 */
public record CreateInventoryItemCommand(Long propertyId, String name, String code, String category, String unit,
                                         Long primaryLocationId, BigDecimal lowStockThreshold, List<StockItem> stocks,
                                         List<StockAdjustmentItem> adjustments, BigDecimal openingQuantity, String operator) {
    public CreateInventoryItemCommand(Long propertyId, String name, String code, String category, String unit, Long primaryLocationId,
                                      BigDecimal lowStockThreshold, List<StockItem> stocks, List<StockAdjustmentItem> adjustments) {
        this(propertyId, name, code, category, unit, primaryLocationId, lowStockThreshold, stocks, adjustments, null, null);
    }
}
