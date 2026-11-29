package com.teamcoworkers.hostera.platform.bookings.application.commands;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PaymentMethod;
import java.math.BigDecimal;
import java.time.Instant;

/** Records a payment of a booking. */
public record RecordPaymentCommand(Long bookingId, BigDecimal amount, PaymentMethod method, Instant paidAt, String reference, Long recordedBy, String idempotencyKey, Integer expectedVersion) {
}
