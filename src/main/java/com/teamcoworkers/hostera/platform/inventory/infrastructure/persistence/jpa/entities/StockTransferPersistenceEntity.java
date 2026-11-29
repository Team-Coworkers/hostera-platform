package com.teamcoworkers.hostera.platform.inventory.infrastructure.persistence.jpa.entities;

import com.teamcoworkers.hostera.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "stock_transfers")
@Getter
@Setter
@NoArgsConstructor
public class StockTransferPersistenceEntity extends AuditableAbstractPersistenceEntity {
    @Column(nullable = false)
    private Long propertyId;
    @Column(nullable = false, unique = true)
    private String reference;
    @Column(nullable = false)
    private Long inventoryItemId;
    private String inventoryItemName;
    @Column(nullable = false)
    private Long fromLocationId;
    private String fromLocationName;
    @Column(nullable = false)
    private Long toLocationId;
    private String toLocationName;
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;
    private String unit;
    @Column(length = 500)
    private String note;
    @Column(nullable = false)
    private Instant transferredAt;
    private String operator;
}
