package com.teamcoworkers.hostera.platform.communications.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import com.teamcoworkers.hostera.platform.communications.domain.repositories.GuestMessageRepository;
import com.teamcoworkers.hostera.platform.communications.infrastructure.persistence.jpa.assemblers.GuestMessagePersistenceAssembler;
import com.teamcoworkers.hostera.platform.communications.infrastructure.persistence.jpa.repositories.GuestMessagePersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Repository adapter that bridges the guest message domain repository with Spring Data JPA. */
@Repository
public class GuestMessageRepositoryImpl implements GuestMessageRepository {
    private final GuestMessagePersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public GuestMessageRepositoryImpl(GuestMessagePersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public List<GuestMessage> findAllByBookingId(Long bookingId) {
        return persistenceRepository.findAllByBookingIdOrderByRecordedAtDescIdDesc(bookingId).stream()
                .map(GuestMessagePersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public GuestMessage save(GuestMessage guestMessage) {
        var saved = persistenceRepository.save(GuestMessagePersistenceAssembler.toPersistenceFromDomain(guestMessage));
        domainEventPublisher.publishAndClearEvents(guestMessage);
        return GuestMessagePersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }
}
