package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/** A recorded payment and the balance of its booking. */
@Schema(name = "RecordedPayment")
public record RecordedPaymentResource(
        PaymentResource payment,
        BigDecimal balanceDue,
        String paymentStatus) {
}
