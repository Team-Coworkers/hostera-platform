package com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PaymentMethod;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Payment aggregate root: money received for a booking. A payment is never edited; an
 * idempotency key makes a repeated request return the payment recorded the first time.
 */
@Getter
public class Payment extends AbstractDomainAggregateRoot<Payment> {
    public static final int MAX_REFERENCE_LENGTH = 80;
    public static final int MAX_IDEMPOTENCY_KEY_LENGTH = 100;

    private Long id;
    private Long propertyId;
    private Long bookingId;
    private BigDecimal amount;
    private PaymentMethod method;
    private Instant paidAt;
    private String reference;
    private Long recordedBy;
    private String idempotencyKey;

    private Payment() {
    }

    public Payment(Long propertyId, Long bookingId, BigDecimal amount, PaymentMethod method, Instant paidAt, String reference,
                   Long recordedBy, String idempotencyKey) {
        if (propertyId == null || propertyId <= 0) throw new IllegalArgumentException("Property id must be a positive number");
        if (bookingId == null || bookingId <= 0) throw new IllegalArgumentException("Booking id must be a positive number");
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("A payment amount is positive and has at most two decimals");
        if (method == null) throw new IllegalArgumentException("The payment method is required");
        if (paidAt == null) throw new IllegalArgumentException("The moment of the payment is required");
        if (recordedBy == null || recordedBy <= 0) throw new IllegalArgumentException("Operator id must be a positive number");
        var trimmedReference = reference == null || reference.isBlank() ? null : reference.trim();
        if (trimmedReference != null && trimmedReference.length() > MAX_REFERENCE_LENGTH)
            throw new IllegalArgumentException("A reference has at most %d characters".formatted(MAX_REFERENCE_LENGTH));
        var trimmedKey = idempotencyKey == null || idempotencyKey.isBlank() ? null : idempotencyKey.trim();
        if (trimmedKey != null && trimmedKey.length() > MAX_IDEMPOTENCY_KEY_LENGTH)
            throw new IllegalArgumentException("An idempotency key has at most %d characters".formatted(MAX_IDEMPOTENCY_KEY_LENGTH));
        this.propertyId = propertyId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.method = method;
        this.paidAt = paidAt;
        this.reference = trimmedReference;
        this.recordedBy = recordedBy;
        this.idempotencyKey = trimmedKey;
    }

    public static Payment reconstitute(Long id, Long propertyId, Long bookingId, BigDecimal amount, PaymentMethod method, Instant paidAt,
                                       String reference, Long recordedBy, String idempotencyKey) {
        var payment = new Payment();
        payment.id = id;
        payment.propertyId = propertyId;
        payment.bookingId = bookingId;
        payment.amount = amount;
        payment.method = method;
        payment.paidAt = paidAt;
        payment.reference = reference == null || reference.isBlank() ? null : reference;
        payment.recordedBy = recordedBy;
        payment.idempotencyKey = idempotencyKey;
        return payment;
    }

    /** @return whether a repeated request asks for this same payment */
    public boolean matches(Long bookingId, BigDecimal amount, PaymentMethod method) {
        return this.bookingId.equals(bookingId) && this.amount.compareTo(amount) == 0 && this.method == method;
    }
}
