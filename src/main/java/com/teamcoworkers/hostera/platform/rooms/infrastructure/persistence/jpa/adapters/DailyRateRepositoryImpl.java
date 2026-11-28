package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.DailyRateRepository;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.assemblers.DailyRatePersistenceAssembler;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.repositories.DailyRatePersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Repository adapter that bridges the DailyRate domain repository with Spring Data JPA. */
@Repository
public class DailyRateRepositoryImpl implements DailyRateRepository {
    private final DailyRatePersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public DailyRateRepositoryImpl(DailyRatePersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    private static DailyRate toDomain(com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.DailyRatePersistenceEntity entity) {
        return DailyRatePersistenceAssembler.toDomainFromPersistence(entity);
    }

    @Override
    public DailyRate save(DailyRate aggregate) {
        var saved = persistenceRepository.save(DailyRatePersistenceAssembler.toPersistenceFromDomain(aggregate));
        domainEventPublisher.publishAndClearEvents(aggregate);
        return toDomain(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    @Override
    public List<DailyRate> findAllByPropertyIdAndPeriod(Long propertyId, LocalDate startDate, LocalDate endDate) {
        var entities = startDate == null && endDate == null
                ? persistenceRepository.findAllByPropertyIdOrderByRateDateAscIdAsc(propertyId)
                : persistenceRepository.findAllByPropertyIdAndRateDateBetweenOrderByRateDateAscIdAsc(propertyId,
                startDate == null ? LocalDate.of(1900, 1, 1) : startDate, endDate == null ? LocalDate.of(9999, 12, 31) : endDate);
        return entities.stream().map(DailyRateRepositoryImpl::toDomain).toList();
    }

    @Override
    public List<DailyRate> findAllByRatePlanIdAndRoomTypeIdAndPeriod(Long ratePlanId, Long roomTypeId, LocalDate startDate, LocalDate endDate) {
        return persistenceRepository.findAllByRatePlanIdAndRoomTypeIdAndRateDateBetweenOrderByRateDateAsc(ratePlanId, roomTypeId, startDate, endDate)
                .stream().map(DailyRateRepositoryImpl::toDomain).toList();
    }

    @Override
    public List<DailyRate> findAllByRoomTypeId(Long roomTypeId) {
        return persistenceRepository.findAllByRoomTypeId(roomTypeId).stream().map(DailyRateRepositoryImpl::toDomain).toList();
    }

    @Override
    public void delete(DailyRate dailyRate) {
        if (dailyRate.getId() != null) persistenceRepository.deleteById(dailyRate.getId());
    }
}
