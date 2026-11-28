package com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.entities;

import com.teamcoworkers.hostera.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/** JPA persistence model of payments; an idempotency key is unique within its booking. */
@Entity
@Table(name = "payments", uniqueConstraints = @UniqueConstraint(columnNames = {"booking_id", "idempotency_key"}))
@Getter
@Setter
@NoArgsConstructor
public class PaymentPersistenceEntity extends AuditableAbstractPersistenceEntity {
    @Column(nullable = false)
    private Long propertyId;
    @Column(name = "booking_id", nullable = false)
    private Long bookingId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private String method;
    @Column(nullable = false)
    private Instant paidAt;
    private String reference;
    private String recordedBy;
    @Column(name = "idempotency_key", length = 100)
    private String idempotencyKey;
}
