package com.teamcoworkers.hostera.platform.inventory.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.StockTransferRepository;
import com.teamcoworkers.hostera.platform.inventory.infrastructure.persistence.jpa.assemblers.StockTransferPersistenceAssembler;
import com.teamcoworkers.hostera.platform.inventory.infrastructure.persistence.jpa.repositories.StockTransferPersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Repository adapter that bridges the stock transfer domain repository with Spring Data JPA. */
@Repository
public class StockTransferRepositoryImpl implements StockTransferRepository {
    private final StockTransferPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public StockTransferRepositoryImpl(StockTransferPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public List<StockTransfer> findAllByPropertyId(Long propertyId, Long inventoryItemId) {
        var entities = inventoryItemId == null
                ? persistenceRepository.findAllByPropertyIdOrderByTransferredAtDescIdDesc(propertyId)
                : persistenceRepository.findAllByPropertyIdAndInventoryItemIdOrderByTransferredAtDescIdDesc(propertyId, inventoryItemId);
        return entities.stream().map(StockTransferPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public StockTransfer save(StockTransfer stockTransfer) {
        var saved = persistenceRepository.save(StockTransferPersistenceAssembler.toPersistenceFromDomain(stockTransfer));
        domainEventPublisher.publishAndClearEvents(stockTransfer);
        return StockTransferPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }
}
