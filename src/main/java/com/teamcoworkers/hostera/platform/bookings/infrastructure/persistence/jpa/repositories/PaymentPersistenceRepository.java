package com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.repositories;

import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.entities.PaymentPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentPersistenceRepository extends JpaRepository<PaymentPersistenceEntity, Long> {
    List<PaymentPersistenceEntity> findAllByBookingIdOrderByPaidAtAscIdAsc(Long bookingId);
    List<PaymentPersistenceEntity> findAllByPropertyIdOrderByPaidAtDescIdDesc(Long propertyId);
    List<PaymentPersistenceEntity> findAllByBookingIdIn(Collection<Long> bookingIds);
    Optional<PaymentPersistenceEntity> findByBookingIdAndIdempotencyKey(Long bookingId, String idempotencyKey);
}
