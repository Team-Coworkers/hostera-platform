package com.teamcoworkers.hostera.platform.inventory.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.inventory.application.commands.CreateInventoryItemCommand;
import com.teamcoworkers.hostera.platform.inventory.application.commands.StockItem;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.InventoryItem;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StorageLocation;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.StockOperation;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.StorageLocationType;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.InventoryItemRepository;
import com.teamcoworkers.hostera.platform.inventory.domain.repositories.StorageLocationRepository;
import com.teamcoworkers.hostera.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryItemOpeningQuantityTest {
    private static final Instant NOW = Instant.parse("2026-11-29T15:00:00Z");

    @Mock private InventoryItemRepository inventoryItemRepository;
    @Mock private StorageLocationRepository storageLocationRepository;
    @Mock private OrganizationsContextFacade organizationsContextFacade;
    @Mock private PropertyClock propertyClock;

    @InjectMocks
    private InventoryItemCommandServiceImpl service;

    private static StorageLocation housekeeping() {
        return StorageLocation.reconstitute(1L, 1L, "Housekeeping", "HK-01", StorageLocationType.WAREHOUSE, "Ground floor",
                "Housekeeping", "");
    }

    private static CreateInventoryItemCommand bathTowels(String openingQuantity, List<StockItem> stocks) {
        return new CreateInventoryItemCommand(1L, "Bath towels", "LIN-BT-001", "linen", "units", 1L, new BigDecimal("30"),
                stocks, List.of(), openingQuantity == null ? null : new BigDecimal(openingQuantity), "Rosa Perez");
    }

    @Test
    void theOpeningQuantityEntersThePrimaryLocationAsOneOpeningAdjustment() {
        when(organizationsContextFacade.existsPropertyById(1L)).thenReturn(true);
        when(inventoryItemRepository.existsByPropertyIdAndCode(1L, "LIN-BT-001")).thenReturn(false);
        when(storageLocationRepository.findById(1L)).thenReturn(Optional.of(housekeeping()));
        when(storageLocationRepository.findAllByPropertyId(1L)).thenReturn(List.of(housekeeping()));
        when(propertyClock.now()).thenReturn(NOW);
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenAnswer(call -> call.getArgument(0));

        var item = service.handle(bathTowels("60", List.of())).toOptional().orElseThrow();

        assertThat(item.quantityAt(1L)).isEqualByComparingTo("60");
        assertThat(item.getAdjustments()).hasSize(1);
        var opening = item.getAdjustments().getFirst();
        assertThat(opening.operation()).isEqualTo(StockOperation.IN);
        assertThat(opening.reason()).isEqualTo(InventoryItem.OPENING_REASON);
        assertThat(opening.locationName()).isEqualTo("Housekeeping");
        assertThat(opening.recordedAt()).isEqualTo(NOW);
        assertThat(opening.operator()).isEqualTo("Rosa Perez");
    }

    @Test
    void anItemWithoutOpeningQuantityStartsWithoutStock() {
        when(organizationsContextFacade.existsPropertyById(1L)).thenReturn(true);
        when(inventoryItemRepository.existsByPropertyIdAndCode(1L, "LIN-BT-001")).thenReturn(false);
        when(storageLocationRepository.findAllByPropertyId(1L)).thenReturn(List.of(housekeeping()));
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenAnswer(call -> call.getArgument(0));

        var item = service.handle(bathTowels(null, List.of())).toOptional().orElseThrow();

        assertThat(item.totalQuantity()).isEqualByComparingTo("0");
        assertThat(item.getAdjustments()).isEmpty();
    }

    @Test
    void rejectsAnOpeningQuantityTogetherWithStocks() {
        when(organizationsContextFacade.existsPropertyById(1L)).thenReturn(true);
        when(inventoryItemRepository.existsByPropertyIdAndCode(1L, "LIN-BT-001")).thenReturn(false);

        var result = service.handle(bathTowels("60", List.of(new StockItem(1L, new BigDecimal("60")))));

        assertThat(result.isFailure()).isTrue();
        verify(inventoryItemRepository, never()).save(any());
    }

    @Test
    void anItemCountedInUnitsHasAWholeOpeningQuantity() {
        when(organizationsContextFacade.existsPropertyById(1L)).thenReturn(true);
        when(inventoryItemRepository.existsByPropertyIdAndCode(1L, "LIN-BT-001")).thenReturn(false);
        when(storageLocationRepository.findById(1L)).thenReturn(Optional.of(housekeeping()));
        when(propertyClock.now()).thenReturn(NOW);

        var result = service.handle(bathTowels("2.5", List.of()));

        assertThat(result.isFailure()).isTrue();
        verify(inventoryItemRepository, never()).save(any());
    }
}
