package com.teamcoworkers.hostera.platform.inventory.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.inventory.application.queries.GetAllStockTransfersByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.inventory.application.queryservices.StockTransferQueryService;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.StockTransferRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockTransferQueryServiceImpl implements StockTransferQueryService {
    private final StockTransferRepository stockTransferRepository;

    public StockTransferQueryServiceImpl(StockTransferRepository stockTransferRepository) {
        this.stockTransferRepository = stockTransferRepository;
    }

    @Override
    public List<StockTransfer> handle(GetAllStockTransfersByPropertyIdQuery query) {
        return stockTransferRepository.findAllByPropertyId(query.propertyId(), query.inventoryItemId());
    }
}
