package com.teamcoworkers.hostera.platform.inventory.infrastructure.persistence.jpa.assemblers;

import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;
import com.teamcoworkers.hostera.platform.inventory.infrastructure.persistence.jpa.entities.StockTransferPersistenceEntity;

/** Maps stock transfers between the domain and the JPA persistence model. */
public final class StockTransferPersistenceAssembler {
    private StockTransferPersistenceAssembler() {
    }

    public static StockTransfer toDomainFromPersistence(StockTransferPersistenceEntity entity) {
        return StockTransfer.reconstitute(entity.getId(), entity.getPropertyId(), entity.getReference(), entity.getInventoryItemId(),
                entity.getInventoryItemName(), entity.getFromLocationId(), entity.getFromLocationName(), entity.getToLocationId(),
                entity.getToLocationName(), entity.getQuantity(), entity.getUnit(), entity.getNote(), entity.getTransferredAt(),
                entity.getOperator());
    }

    public static StockTransferPersistenceEntity toPersistenceFromDomain(StockTransfer transfer) {
        var entity = new StockTransferPersistenceEntity();
        if (transfer.getId() != null) entity.setId(transfer.getId());
        entity.setPropertyId(transfer.getPropertyId());
        entity.setReference(transfer.getReference());
        entity.setInventoryItemId(transfer.getInventoryItemId());
        entity.setInventoryItemName(transfer.getInventoryItemName());
        entity.setFromLocationId(transfer.getFromLocationId());
        entity.setFromLocationName(transfer.getFromLocationName());
        entity.setToLocationId(transfer.getToLocationId());
        entity.setToLocationName(transfer.getToLocationName());
        entity.setQuantity(transfer.getQuantity());
        entity.setUnit(transfer.getUnit());
        entity.setNote(transfer.getNote());
        entity.setTransferredAt(transfer.getTransferredAt());
        entity.setOperator(transfer.getOperator());
        return entity;
    }
}
