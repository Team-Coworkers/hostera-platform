package com.teamcoworkers.hostera.platform.inventory.application.commandservices;

import com.teamcoworkers.hostera.platform.inventory.application.commands.TransferStockCommand;
import com.teamcoworkers.hostera.platform.inventory.application.errors.InventoryError;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

public interface StockTransferCommandService {
    Result<StockTransfer, InventoryError> handle(TransferStockCommand command);
}
