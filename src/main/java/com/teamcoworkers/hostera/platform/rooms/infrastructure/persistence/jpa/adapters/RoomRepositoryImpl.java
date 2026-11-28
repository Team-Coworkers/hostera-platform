package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.assemblers.RoomPersistenceAssembler;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.repositories.RoomPersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Repository adapter that bridges the Room domain repository with Spring Data JPA. */
@Repository
public class RoomRepositoryImpl implements RoomRepository {
    private final RoomPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public RoomRepositoryImpl(RoomPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    private static Room toDomain(com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.RoomPersistenceEntity entity) {
        return RoomPersistenceAssembler.toDomainFromPersistence(entity);
    }

    @Override
    public Room save(Room aggregate) {
        var saved = persistenceRepository.save(RoomPersistenceAssembler.toPersistenceFromDomain(aggregate));
        domainEventPublisher.publishAndClearEvents(aggregate);
        return toDomain(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }
 
    @Override
    public Optional<Room> findById(Long id) {
        return persistenceRepository.findById(id).map(RoomRepositoryImpl::toDomain);
    }

    @Override
    public List<Room> findAllByPropertyId(Long propertyId) {
        return persistenceRepository.findAllByPropertyIdOrderByIdAsc(propertyId).stream().map(RoomRepositoryImpl::toDomain).toList();
    }

    @Override
    public boolean existsById(Long id) {
        return persistenceRepository.existsById(id);
    }

    @Override
    public boolean existsByPropertyIdAndNumberAndIdIsNot(Long propertyId, String number, Long excludedRoomId) {
        return excludedRoomId == null
                ? persistenceRepository.existsByPropertyIdAndRoomNumberIgnoreCase(propertyId, number)
                : persistenceRepository.existsByPropertyIdAndRoomNumberIgnoreCaseAndIdIsNot(propertyId, number, excludedRoomId);
    }

    @Override
    public boolean existsByRoomTypeId(Long roomTypeId) {
        return persistenceRepository.existsByRoomTypeId(roomTypeId);
    }
}
