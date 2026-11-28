package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.assemblers.RatePlanPersistenceAssembler;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.repositories.RatePlanPersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Repository adapter that bridges the RatePlan domain repository with Spring Data JPA. */
@Repository
public class RatePlanRepositoryImpl implements RatePlanRepository {
    private final RatePlanPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public RatePlanRepositoryImpl(RatePlanPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    private static RatePlan toDomain(com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.RatePlanPersistenceEntity entity) {
        return RatePlanPersistenceAssembler.toDomainFromPersistence(entity);
    }

    @Override
    public RatePlan save(RatePlan aggregate) {
        var saved = persistenceRepository.save(RatePlanPersistenceAssembler.toPersistenceFromDomain(aggregate));
        domainEventPublisher.publishAndClearEvents(aggregate);
        return toDomain(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    @Override
    public Optional<RatePlan> findById(Long id) {
        return persistenceRepository.findById(id).map(RatePlanRepositoryImpl::toDomain);
    }

    @Override
    public List<RatePlan> findAllByPropertyId(Long propertyId) {
        return persistenceRepository.findAllByPropertyIdOrderByIdAsc(propertyId).stream().map(RatePlanRepositoryImpl::toDomain).toList();
    }

    @Override
    public boolean existsById(Long id) {
        return persistenceRepository.existsById(id);
    }

    @Override
    public boolean existsByPropertyIdAndNameAndIdIsNot(Long propertyId, String name, Long excludedRatePlanId) {
        return excludedRatePlanId == null
                ? persistenceRepository.existsByPropertyIdAndNameIgnoreCase(propertyId, name)
                : persistenceRepository.existsByPropertyIdAndNameIgnoreCaseAndIdIsNot(propertyId, name, excludedRatePlanId);
    }

    @Override
    public boolean existsByRoomTypeId(Long roomTypeId) {
        return persistenceRepository.existsByListedRoomTypeId(roomTypeId);
    }
}
