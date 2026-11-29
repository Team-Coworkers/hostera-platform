package com.teamcoworkers.hostera.platform.inventory.domain.repositories;

import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;

import java.util.List;

/** Domain repository of {@link StockTransfer} aggregates. */
public interface StockTransferRepository {
    /** @return the transfers of the property, the newest first, optionally only those of one inventory item */
    List<StockTransfer> findAllByPropertyId(Long propertyId, Long inventoryItemId);
    StockTransfer save(StockTransfer stockTransfer);
    long count();
}
