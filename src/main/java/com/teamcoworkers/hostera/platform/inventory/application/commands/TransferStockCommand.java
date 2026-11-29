package com.teamcoworkers.hostera.platform.inventory.application.commands;

import java.math.BigDecimal;

/** Moves stock of an inventory item between two storage locations of its property. */
public record TransferStockCommand(Long propertyId, Long inventoryItemId, Long fromLocationId, Long toLocationId,
                                   BigDecimal quantity, String note, String operator) {
}
