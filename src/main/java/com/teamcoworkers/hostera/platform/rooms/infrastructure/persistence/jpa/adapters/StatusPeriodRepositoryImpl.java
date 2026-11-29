package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.assemblers.StatusPeriodPersistenceAssembler;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.repositories.StatusPeriodPersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Repository adapter that bridges the StatusPeriod domain repository with Spring Data JPA. */
@Repository
public class StatusPeriodRepositoryImpl implements StatusPeriodRepository {
    private final StatusPeriodPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public StatusPeriodRepositoryImpl(StatusPeriodPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    private static StatusPeriod toDomain(com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.StatusPeriodPersistenceEntity entity) {
        return StatusPeriodPersistenceAssembler.toDomainFromPersistence(entity);
    }

    @Override
    public StatusPeriod save(StatusPeriod aggregate) {
        var saved = persistenceRepository.save(StatusPeriodPersistenceAssembler.toPersistenceFromDomain(aggregate));
        domainEventPublisher.publishAndClearEvents(aggregate);
        return toDomain(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    @Override
    public List<StatusPeriod> findAllByPropertyIdAndPeriod(Long propertyId, LocalDate from, LocalDate to) {
        return persistenceRepository.findAllByPropertyIdOrderByStartDateAscIdAsc(propertyId).stream()
                .filter(entity -> to == null || !entity.getStartDate().isAfter(to))
                .filter(entity -> from == null || !entity.getEndDate().isBefore(from))
                .map(StatusPeriodRepositoryImpl::toDomain).toList();
    }

    @Override
    public List<StatusPeriod> findAllByRoomIdAndPeriod(Long roomId, LocalDate startDate, LocalDate endDate) {
        return persistenceRepository.findAllByRoomIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateAsc(roomId, endDate, startDate)
                .stream().map(StatusPeriodRepositoryImpl::toDomain).toList();
    }

    @Override
    public List<StatusPeriod> findAllByRoomId(Long roomId) {
        return persistenceRepository.findAllByRoomIdOrderByStartDateAscIdAsc(roomId).stream().map(StatusPeriodRepositoryImpl::toDomain).toList();
    }

    @Override
    public void delete(StatusPeriod statusPeriod) {
        if (statusPeriod.getId() != null) persistenceRepository.deleteById(statusPeriod.getId());
    }
}
