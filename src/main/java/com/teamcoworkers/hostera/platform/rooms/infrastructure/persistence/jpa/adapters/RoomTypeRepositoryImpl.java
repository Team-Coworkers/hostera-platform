package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RoomType;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomTypeRepository;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.assemblers.RoomTypePersistenceAssembler;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.repositories.RoomTypePersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Repository adapter that bridges the RoomType domain repository with Spring Data JPA. */
@Repository
public class RoomTypeRepositoryImpl implements RoomTypeRepository {
    private final RoomTypePersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public RoomTypeRepositoryImpl(RoomTypePersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    private static RoomType toDomain(com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.RoomTypePersistenceEntity entity) {
        return RoomTypePersistenceAssembler.toDomainFromPersistence(entity);
    }

    @Override
    public RoomType save(RoomType aggregate) {
        var saved = persistenceRepository.save(RoomTypePersistenceAssembler.toPersistenceFromDomain(aggregate));
        domainEventPublisher.publishAndClearEvents(aggregate);
        return toDomain(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    @Override
    public Optional<RoomType> findById(Long id) {
        return persistenceRepository.findById(id).map(RoomTypeRepositoryImpl::toDomain);
    }

    @Override
    public List<RoomType> findAllByPropertyId(Long propertyId) {
        return persistenceRepository.findAllByPropertyIdOrderByIdAsc(propertyId).stream().map(RoomTypeRepositoryImpl::toDomain).toList();
    }

    @Override
    public boolean existsById(Long id) {
        return persistenceRepository.existsById(id);
    }

    @Override
    public boolean existsByPropertyIdAndNameAndIdIsNot(Long propertyId, String name, Long excludedRoomTypeId) {
        return excludedRoomTypeId == null
                ? persistenceRepository.existsByPropertyIdAndNameIgnoreCase(propertyId, name)
                : persistenceRepository.existsByPropertyIdAndNameIgnoreCaseAndIdIsNot(propertyId, name, excludedRoomTypeId);
    }

    @Override
    public void deleteById(Long id) {
        persistenceRepository.deleteById(id);
    }
}
