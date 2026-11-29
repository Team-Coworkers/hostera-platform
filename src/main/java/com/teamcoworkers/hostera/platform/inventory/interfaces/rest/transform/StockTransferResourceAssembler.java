package com.teamcoworkers.hostera.platform.inventory.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.inventory.application.commands.TransferStockCommand;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;
import com.teamcoworkers.hostera.platform.inventory.interfaces.rest.resources.StockTransferResource;
import com.teamcoworkers.hostera.platform.inventory.interfaces.rest.resources.TransferStockResource;

public final class StockTransferResourceAssembler {
    private StockTransferResourceAssembler() {
    }

    public static TransferStockCommand toCommand(Long propertyId, TransferStockResource resource) {
        return new TransferStockCommand(propertyId, resource.inventoryItemId(), resource.fromLocationId(), resource.toLocationId(),
                resource.quantity(), resource.note(), resource.operator());
    }

    public static StockTransferResource toResource(StockTransfer transfer) {
        return new StockTransferResource(transfer.getId(), transfer.getPropertyId(), transfer.getReference(), transfer.getInventoryItemId(),
                transfer.getInventoryItemName(), transfer.getFromLocationId(), transfer.getFromLocationName(), transfer.getToLocationId(),
                transfer.getToLocationName(), transfer.getQuantity(), transfer.getUnit(), transfer.getNote(), transfer.getTransferredAt(),
                transfer.getOperator());
    }
}
