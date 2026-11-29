package com.teamcoworkers.hostera.platform.inventory.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.inventory.application.commands.TransferStockCommand;
import com.teamcoworkers.hostera.platform.inventory.application.commandservices.StockTransferCommandService;
import com.teamcoworkers.hostera.platform.inventory.application.errors.InventoryError;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StorageLocation;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.InventoryItemRepository;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.StockTransferRepository;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.StorageLocationRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Moves stock between the storage locations of a property. The inventory item applies the transfer
 * to its stock and records its two adjustments, and the transfer is saved in the same transaction,
 * so a transfer that would leave a location with negative stock changes nothing.
 */
@Service
public class StockTransferCommandServiceImpl implements StockTransferCommandService {
    private final InventoryItemRepository inventoryItemRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final StockTransferRepository stockTransferRepository;
    private final PropertyClock propertyClock;

    public StockTransferCommandServiceImpl(InventoryItemRepository inventoryItemRepository,
                                           StorageLocationRepository storageLocationRepository,
                                           StockTransferRepository stockTransferRepository, PropertyClock propertyClock) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.storageLocationRepository = storageLocationRepository;
        this.stockTransferRepository = stockTransferRepository;
        this.propertyClock = propertyClock;
    }

    @Override
    @Transactional
    public Result<StockTransfer, InventoryError> handle(TransferStockCommand command) {
        if (command.propertyId() == null || command.inventoryItemId() == null || command.fromLocationId() == null
                || command.toLocationId() == null) return Result.failure(InventoryError.INVALID_INPUT);
        if (command.quantity() == null || command.quantity().signum() <= 0) return Result.failure(InventoryError.INVALID_TRANSFER_QUANTITY);
        var item = inventoryItemRepository.findById(command.inventoryItemId())
                .filter(found -> Objects.equals(found.getPropertyId(), command.propertyId()));
        if (item.isEmpty()) return Result.failure(InventoryError.INVENTORY_ITEM_NOT_FOUND);
        if (command.fromLocationId().equals(command.toLocationId())) return Result.failure(InventoryError.SAME_STORAGE_LOCATION);
        var locations = storageLocationRepository.findAllByPropertyId(command.propertyId()).stream()
                .collect(Collectors.toMap(StorageLocation::getId, Function.identity()));
        var from = locations.get(command.fromLocationId());
        var to = locations.get(command.toLocationId());
        if (from == null || to == null) return Result.failure(InventoryError.STORAGE_LOCATION_NOT_FOUND);
        var reference = "transfer-" + UUID.randomUUID();
        var transferredAt = propertyClock.now();
        try {
            item.get().transferStock(reference, from.getId(), from.getName(), to.getId(), to.getName(), command.quantity(),
                    command.note(), transferredAt, command.operator());
        } catch (IllegalStateException exception) {
            return Result.failure(InventoryError.INSUFFICIENT_STOCK);
        } catch (IllegalArgumentException exception) {
            return Result.failure(InventoryError.INVALID_TRANSFER_QUANTITY);
        }
        var savedItem = inventoryItemRepository.save(item.get());
        return Result.success(stockTransferRepository.save(StockTransfer.record(command.propertyId(), reference, savedItem,
                from.getId(), from.getName(), to.getId(), to.getName(), command.quantity(), command.note(), transferredAt,
                command.operator())));
    }
}
