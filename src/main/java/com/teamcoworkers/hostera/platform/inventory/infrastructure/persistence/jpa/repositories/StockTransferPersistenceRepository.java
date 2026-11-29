package com.teamcoworkers.hostera.platform.inventory.infrastructure.persistence.jpa.repositories;

import com.teamcoworkers.hostera.platform.inventory.infrastructure.persistence.jpa.entities.StockTransferPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockTransferPersistenceRepository extends JpaRepository<StockTransferPersistenceEntity, Long> {
    List<StockTransferPersistenceEntity> findAllByPropertyIdOrderByTransferredAtDescIdDesc(Long propertyId);
    List<StockTransferPersistenceEntity> findAllByPropertyIdAndInventoryItemIdOrderByTransferredAtDescIdDesc(Long propertyId, Long inventoryItemId);
}
