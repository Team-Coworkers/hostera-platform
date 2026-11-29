package com.teamcoworkers.hostera.platform.inventory.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.inventory.application.commands.TransferStockCommand;
import com.teamcoworkers.hostera.platform.inventory.application.errors.InventoryError;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.InventoryItem;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StorageLocation;
import com.teamcoworkers.hostera.platform.inventory.domain.model.entities.StockAdjustment;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.InventoryUnit;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.Stock;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.StockOperation;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.StorageLocationType;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.InventoryItemRepository;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.StockTransferRepository;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.StorageLocationRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockTransferCommandServiceImplTest {
    private static final Instant NOW = Instant.parse("2026-11-29T15:00:00Z");

    @Mock private InventoryItemRepository inventoryItemRepository;
    @Mock private StorageLocationRepository storageLocationRepository;
    @Mock private StockTransferRepository stockTransferRepository;
    @Mock private PropertyClock propertyClock;

    @InjectMocks
    private StockTransferCommandServiceImpl service;

    private static InventoryItem bathTowels() {
        var opening = new StockAdjustment("opening-1-1", StockOperation.IN, new BigDecimal("60"), 1L, "Housekeeping",
                InventoryItem.OPENING_REASON, "", Instant.parse("2026-10-04T10:00:00Z"), "Demo operator", null);
        return InventoryItem.reconstitute(1L, 1L, "Bath towels", "LIN-BT-001", "linen", InventoryUnit.UNITS, 1L,
                new BigDecimal("30"), List.of(new Stock(1L, new BigDecimal("60"))), List.of(opening));
    }

    private static List<StorageLocation> locations() {
        return List.of(StorageLocation.reconstitute(1L, 1L, "Housekeeping", "HK-01", StorageLocationType.WAREHOUSE, "Ground floor",
                        "Housekeeping", ""),
                StorageLocation.reconstitute(3L, 1L, "Floor 3 closet", "FL3-01", StorageLocationType.WAREHOUSE, "Floor 3",
                        "Housekeeping", ""));
    }

    private static TransferStockCommand transfer(String quantity) {
        return new TransferStockCommand(1L, 1L, 1L, 3L, new BigDecimal(quantity), "Restock", "Rosa Perez");
    }

    @Test
    void movesTheStockAndSavesTheItemAndTheTransfer() {
        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(bathTowels()));
        when(storageLocationRepository.findAllByPropertyId(1L)).thenReturn(locations());
        when(propertyClock.now()).thenReturn(NOW);
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenAnswer(call -> call.getArgument(0));
        when(stockTransferRepository.save(any(StockTransfer.class))).thenAnswer(call -> call.getArgument(0));

        var result = service.handle(transfer("10"));

        assertThat(result.isSuccess()).isTrue();
        var saved = result.toOptional().orElseThrow();
        assertThat(saved.getFromLocationName()).isEqualTo("Housekeeping");
        assertThat(saved.getToLocationName()).isEqualTo("Floor 3 closet");
        assertThat(saved.getQuantity()).isEqualByComparingTo("10");
        assertThat(saved.getUnit()).isEqualTo("units");
        assertThat(saved.getTransferredAt()).isEqualTo(NOW);
        assertThat(saved.getReference()).startsWith("transfer-");
        verify(inventoryItemRepository).save(any(InventoryItem.class));
    }

    @Test
    void rejectsATransferThatWouldLeaveNegativeStockWithoutSavingAnything() {
        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(bathTowels()));
        when(storageLocationRepository.findAllByPropertyId(1L)).thenReturn(locations());
        when(propertyClock.now()).thenReturn(NOW);

        var result = service.handle(transfer("61"));

        assertThat(result).isEqualTo(Result.failure(InventoryError.INSUFFICIENT_STOCK));
        verify(inventoryItemRepository, never()).save(any());
        verify(stockTransferRepository, never()).save(any());
    }

    @Test
    void answersTheErrorOfEachInvalidRequest() {
        lenient().when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(bathTowels()));
        lenient().when(storageLocationRepository.findAllByPropertyId(1L)).thenReturn(locations());

        assertThat(service.handle(transfer("0"))).isEqualTo(Result.failure(InventoryError.INVALID_TRANSFER_QUANTITY));
        assertThat(service.handle(new TransferStockCommand(1L, 1L, 1L, 1L, BigDecimal.ONE, "", "")))
                .isEqualTo(Result.failure(InventoryError.SAME_STORAGE_LOCATION));
        assertThat(service.handle(new TransferStockCommand(1L, 1L, 1L, 9L, BigDecimal.ONE, "", "")))
                .isEqualTo(Result.failure(InventoryError.STORAGE_LOCATION_NOT_FOUND));
        assertThat(service.handle(new TransferStockCommand(2L, 1L, 1L, 3L, BigDecimal.ONE, "", "")))
                .isEqualTo(Result.failure(InventoryError.INVENTORY_ITEM_NOT_FOUND));
    }
}
