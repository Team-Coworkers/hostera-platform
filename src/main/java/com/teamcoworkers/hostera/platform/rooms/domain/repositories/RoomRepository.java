package com.teamcoworkers.hostera.platform.rooms.domain.repositories;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;

import java.util.List;
import java.util.Optional;

/** Domain repository of {@link Room} aggregates. */
public interface RoomRepository {
    Optional<Room> findById(Long id);
    List<Room> findAllByPropertyId(Long propertyId);
    boolean existsById(Long id);
    boolean existsByPropertyIdAndNumberAndIdIsNot(Long propertyId, String number, Long excludedRoomId);
    boolean existsByRoomTypeId(Long roomTypeId);
    Room save(Room room);
    long count();
}
