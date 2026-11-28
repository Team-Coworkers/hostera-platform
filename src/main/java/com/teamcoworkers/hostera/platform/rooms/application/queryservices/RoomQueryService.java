package com.teamcoworkers.hostera.platform.rooms.application.queryservices;

import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllRoomsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomAvailabilityByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomByIdQuery;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomAvailability;

import java.util.List;
import java.util.Optional;

public interface RoomQueryService {
    List<Room> handle(GetAllRoomsByPropertyIdQuery query);
    Optional<Room> handle(GetRoomByIdQuery query);
    List<RoomAvailability> handle(GetRoomAvailabilityByPropertyIdQuery query);
}
