package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.assemblers;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.RoomPersistenceEntity;

/** Maps rooms between the domain and the JPA persistence model. */
public final class RoomPersistenceAssembler {
    private RoomPersistenceAssembler() {
    }

    public static Room toDomainFromPersistence(RoomPersistenceEntity entity) {
        return Room.reconstitute(entity.getId(), entity.getPropertyId(), entity.getRoomNumber(), entity.getRoomTypeId(), entity.getFloor());
    }

    public static RoomPersistenceEntity toPersistenceFromDomain(Room room) {
        var entity = new RoomPersistenceEntity();
        if (room.getId() != null) entity.setId(room.getId());
        entity.setPropertyId(room.getPropertyId());
        entity.setRoomNumber(room.getNumber());
        entity.setRoomTypeId(room.getRoomTypeId());
        entity.setFloor(room.getFloor());
        return entity;
    }
}
