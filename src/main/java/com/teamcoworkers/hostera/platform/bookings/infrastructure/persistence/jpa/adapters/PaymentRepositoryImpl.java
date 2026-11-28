package com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Payment;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.PaymentRepository;
import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.assemblers.PaymentPersistenceAssembler;
import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.repositories.PaymentPersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Repository adapter that bridges the payment domain repository with Spring Data JPA. */
@Repository
public class PaymentRepositoryImpl implements PaymentRepository {
    private final PaymentPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public PaymentRepositoryImpl(PaymentPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public List<Payment> findAllByBookingId(Long bookingId) {
        return persistenceRepository.findAllByBookingIdOrderByPaidAtAscIdAsc(bookingId).stream()
                .map(PaymentPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public List<Payment> findAllByPropertyId(Long propertyId) {
        return persistenceRepository.findAllByPropertyIdOrderByPaidAtDescIdDesc(propertyId).stream()
                .map(PaymentPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public Optional<Payment> findByBookingIdAndIdempotencyKey(Long bookingId, String idempotencyKey) {
        return persistenceRepository.findByBookingIdAndIdempotencyKey(bookingId, idempotencyKey)
                .map(PaymentPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public Map<Long, BigDecimal> sumAmountsByBookingIds(Collection<Long> bookingIds) {
        if (bookingIds.isEmpty()) return Map.of();
        return persistenceRepository.findAllByBookingIdIn(bookingIds).stream()
                .collect(Collectors.groupingBy(payment -> payment.getBookingId(),
                        Collectors.reducing(BigDecimal.ZERO, payment -> payment.getAmount(), BigDecimal::add)));
    }

    @Override
    public Payment save(Payment payment) {
        var saved = persistenceRepository.saveAndFlush(PaymentPersistenceAssembler.toPersistenceFromDomain(payment));
        domainEventPublisher.publishAndClearEvents(payment);
        return PaymentPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }
}
