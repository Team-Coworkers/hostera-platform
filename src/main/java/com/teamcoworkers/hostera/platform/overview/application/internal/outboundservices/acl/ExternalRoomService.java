package com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.RoomFact;
import com.teamcoworkers.hostera.platform.rooms.interfaces.acl.RoomsContextFacade;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** What the overview context reads from the rooms context: the rooms of a property and their status on a day. */
@Service("overviewExternalRoomService")
public class ExternalRoomService {
    private final RoomsContextFacade roomsContextFacade;

    public ExternalRoomService(RoomsContextFacade roomsContextFacade) {
        this.roomsContextFacade = roomsContextFacade;
    }

    /** @return every room of the property with its status on the date */
    public List<RoomFact> fetchRooms(Long propertyId, LocalDate date) {
        return roomsContextFacade.fetchRoomStatusesOn(propertyId, date).stream()
                .map(room -> new RoomFact(room.roomId(), room.number(), room.status()))
                .toList();
    }
}
