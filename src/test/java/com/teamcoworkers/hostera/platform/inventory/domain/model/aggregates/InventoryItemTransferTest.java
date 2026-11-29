package com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.inventory.domain.model.entities.StockAdjustment;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.InventoryUnit;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.Stock;
import com.teamcoworkers.hostera.platform.inventory.domain.model.valueobjects.StockOperation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InventoryItemTransferTest {
    private static final Instant AT = Instant.parse("2026-11-29T15:00:00Z");

    private static InventoryItem bathTowels() {
        var opening = new StockAdjustment("opening-1-1", StockOperation.IN, new BigDecimal("60"), 1L, "Housekeeping",
                InventoryItem.OPENING_REASON, "", Instant.parse("2026-10-04T10:00:00Z"), "Demo operator", null);
        return InventoryItem.reconstitute(1L, 1L, "Bath towels", "LIN-BT-001", "linen", InventoryUnit.UNITS, 1L,
                new BigDecimal("30"), List.of(new Stock(1L, new BigDecimal("60"))), List.of(opening));
    }

    @Test
    void movesTheStockAndRecordsOneAdjustmentOutAndOneInWithTheSameReference() {
        var item = bathTowels().transferStock("transfer-1", 1L, "Housekeeping", 3L, "Floor 3 closet", new BigDecimal("10"),
                "Restock", AT, "Rosa Perez");

        assertThat(item.quantityAt(1L)).isEqualByComparingTo("50");
        assertThat(item.quantityAt(3L)).isEqualByComparingTo("10");
        assertThat(item.totalQuantity()).isEqualByComparingTo("60");
        assertThat(item.getAdjustments()).hasSize(3);
        var out = item.getAdjustments().get(1);
        var in = item.getAdjustments().get(2);
        assertThat(out.operation()).isEqualTo(StockOperation.OUT);
        assertThat(out.locationId()).isEqualTo(1L);
        assertThat(in.operation()).isEqualTo(StockOperation.IN);
        assertThat(in.locationId()).isEqualTo(3L);
        assertThat(out.transferId()).isEqualTo("transfer-1").isEqualTo(in.transferId());
        assertThat(out.reason()).isEqualTo(InventoryItem.TRANSFER_REASON);
    }

    @Test
    void addsToTheStockThatTheDestinationAlreadyHolds() {
        var item = bathTowels().transferStock("transfer-1", 1L, "Housekeeping", 3L, "Floor 3 closet", new BigDecimal("10"),
                "", AT, "");
        item.transferStock("transfer-2", 1L, "Housekeeping", 3L, "Floor 3 closet", new BigDecimal("5"), "", AT, "");

        assertThat(item.quantityAt(3L)).isEqualByComparingTo("15");
        assertThat(item.getStocks()).hasSize(2);
    }

    @Test
    void neverLeavesNegativeStockAndChangesNothingWhenTheOriginHasNotEnough() {
        var item = bathTowels();

        assertThatThrownBy(() -> item.transferStock("transfer-1", 1L, "Housekeeping", 3L, "Floor 3 closet", new BigDecimal("61"),
                "", AT, "")).isInstanceOf(IllegalStateException.class);
        assertThat(item.quantityAt(1L)).isEqualByComparingTo("60");
        assertThat(item.getAdjustments()).hasSize(1);
    }

    @Test
    void rejectsTheSameLocationAndQuantitiesThatAreNotPositiveOrWhole() {
        var item = bathTowels();

        assertThatThrownBy(() -> item.transferStock("t", 1L, "Housekeeping", 1L, "Housekeeping", BigDecimal.ONE, "", AT, ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> item.transferStock("t", 1L, "Housekeeping", 3L, "Floor 3", BigDecimal.ZERO, "", AT, ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> item.transferStock("t", 1L, "Housekeeping", 3L, "Floor 3", new BigDecimal("1.5"), "", AT, ""))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
