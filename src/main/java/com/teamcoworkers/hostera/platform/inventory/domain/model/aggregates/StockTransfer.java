package com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Stock transfer aggregate root: stock of one inventory item moved from one storage location of a
 * property to another. The stock of the item changes in the same transaction, through two stock
 * adjustments that carry the {@link #getReference() reference} of the transfer. A transfer is never
 * edited afterwards.
 * <p>
 * Invariants: it belongs to a property and to an inventory item; the origin and the destination are
 * different storage locations; the quantity is greater than zero; and it has a reference and a moment.
 * </p>
 */
@Getter
public class StockTransfer extends AbstractDomainAggregateRoot<StockTransfer> {
    private Long id;
    private Long propertyId;
    private String reference;
    private Long inventoryItemId;
    private String inventoryItemName;
    private Long fromLocationId;
    private String fromLocationName;
    private Long toLocationId;
    private String toLocationName;
    private BigDecimal quantity;
    private String unit;
    private String note;
    private Instant transferredAt;
    private String operator;

    private StockTransfer() {
    }

    /** Records a transfer that the inventory item already applied to its stock. */
    public static StockTransfer record(Long propertyId, String reference, InventoryItem item, Long fromLocationId,
                                       String fromLocationName, Long toLocationId, String toLocationName, BigDecimal quantity,
                                       String note, Instant transferredAt, String operator) {
        if (item == null) throw new IllegalArgumentException("The inventory item is required");
        return reconstitute(null, propertyId, reference, item.getId(), item.getName(), fromLocationId, fromLocationName,
                toLocationId, toLocationName, quantity, item.getUnit().value(), note, transferredAt, operator);
    }

    public static StockTransfer reconstitute(Long id, Long propertyId, String reference, Long inventoryItemId,
                                             String inventoryItemName, Long fromLocationId, String fromLocationName,
                                             Long toLocationId, String toLocationName, BigDecimal quantity, String unit,
                                             String note, Instant transferredAt, String operator) {
        if (propertyId == null || propertyId <= 0) throw new IllegalArgumentException("Property id must be a positive number");
        if (reference == null || reference.isBlank()) throw new IllegalArgumentException("The transfer reference is required");
        if (inventoryItemId == null || inventoryItemId <= 0)
            throw new IllegalArgumentException("Inventory item id must be a positive number");
        if (fromLocationId == null || toLocationId == null)
            throw new IllegalArgumentException("A transfer needs an origin and a destination location");
        if (fromLocationId.equals(toLocationId))
            throw new IllegalArgumentException("A transfer moves stock between two different storage locations");
        if (quantity == null || quantity.signum() <= 0)
            throw new IllegalArgumentException("The transferred quantity must be greater than zero");
        if (transferredAt == null) throw new IllegalArgumentException("The moment of the transfer is required");
        var transfer = new StockTransfer();
        transfer.id = id;
        transfer.propertyId = propertyId;
        transfer.reference = reference.trim();
        transfer.inventoryItemId = inventoryItemId;
        transfer.inventoryItemName = inventoryItemName == null ? "" : inventoryItemName.trim();
        transfer.fromLocationId = fromLocationId;
        transfer.fromLocationName = fromLocationName == null ? "" : fromLocationName.trim();
        transfer.toLocationId = toLocationId;
        transfer.toLocationName = toLocationName == null ? "" : toLocationName.trim();
        transfer.quantity = quantity;
        transfer.unit = unit;
        transfer.note = note == null ? "" : note.trim();
        transfer.transferredAt = transferredAt;
        transfer.operator = operator == null ? "" : operator.trim();
        return transfer;
    }
}
