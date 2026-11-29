package com.teamcoworkers.hostera.platform.bookings.application.commandservices;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Payment;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PaymentStatus;

import java.math.BigDecimal;

/**
 * A payment and the balance of its booking.
 *
 * @param replay whether the payment had already been recorded with the same idempotency key
 */
public record RecordedPayment(Payment payment, BigDecimal balanceDue, PaymentStatus paymentStatus, int bookingVersion, boolean replay) {
}
