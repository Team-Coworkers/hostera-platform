package com.teamcoworkers.hostera.platform.inventory.application.queryservices;

import com.teamcoworkers.hostera.platform.inventory.application.queries.GetAllStockTransfersByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;

import java.util.List;

public interface StockTransferQueryService {
    List<StockTransfer> handle(GetAllStockTransfersByPropertyIdQuery query);
}
