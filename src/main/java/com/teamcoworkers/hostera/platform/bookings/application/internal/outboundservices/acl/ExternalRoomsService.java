package com.teamcoworkers.hostera.platform.bookings.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.rooms.interfaces.acl.RoomsContextFacade;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import org.springframework.stereotype.Service;


/** What the bookings context asks and tells the rooms context. */
@Service("bookingsExternalRoomsService")
public class ExternalRoomsService {

    private final RoomsContextFacade roomsContextFacade;

    private final PropertyClock propertyClock;

    public ExternalRoomsService(RoomsContextFacade roomsContextFacade, PropertyClock propertyClock) {
        this.roomsContextFacade = roomsContextFacade;
        this.propertyClock = propertyClock;
    }

    /** @return whether the room is blocked or out of service today */
    public boolean isRoomBlockedToday(Long roomId) {
        return roomsContextFacade.isRoomBlockedOn(roomId, propertyClock.today());
    }

    /**
     * A checked-in booking already shows its room as occupied in the availability calendar, so the
     * rooms context keeps nothing for it.
     *
     * @return whether the room exists
     */
    public boolean markRoomAsOccupied(Long roomId) {
        return roomsContextFacade.existsRoomById(roomId);
    }

    /** @return whether the room was marked as needing cleaning today */
    public boolean markRoomAsNeedsCleaning(Long roomId) {
        return roomsContextFacade.markRoomForCleaning(roomId, propertyClock.today(), "Cleaning after check-out");
    }
}
