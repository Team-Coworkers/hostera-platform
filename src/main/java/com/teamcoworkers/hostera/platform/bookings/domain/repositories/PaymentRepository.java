package com.teamcoworkers.hostera.platform.bookings.domain.repositories;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Payment;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Domain repository of {@link Payment} aggregates. */
public interface PaymentRepository {
    List<Payment> findAllByBookingId(Long bookingId);
    List<Payment> findAllByPropertyId(Long propertyId);
    Optional<Payment> findByBookingIdAndIdempotencyKey(Long bookingId, String idempotencyKey);
    /** @return the paid amount of each booking that has payments */
    Map<Long, BigDecimal> sumAmountsByBookingIds(Collection<Long> bookingIds);
    Payment save(Payment payment);
    long count();
}
