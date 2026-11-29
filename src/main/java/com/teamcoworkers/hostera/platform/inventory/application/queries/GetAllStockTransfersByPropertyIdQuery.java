package com.teamcoworkers.hostera.platform.inventory.application.queries;

/** @param inventoryItemId when given, only the transfers of this inventory item */
public record GetAllStockTransfersByPropertyIdQuery(Long propertyId, Long inventoryItemId) {
}
