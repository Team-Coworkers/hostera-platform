package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.rooms.interfaces.acl.RoomsContextFacade;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import org.springframework.stereotype.Service;


/** Asks the rooms context whether a room is blocked or out of service. */
@Service("accessControlExternalRoomsService")
public class ExternalRoomsService {

    private final RoomsContextFacade roomsContextFacade;

    private final PropertyClock propertyClock;

    public ExternalRoomsService(RoomsContextFacade roomsContextFacade, PropertyClock propertyClock) {
        this.roomsContextFacade = roomsContextFacade;
        this.propertyClock = propertyClock;
    }

    /** @return whether the room is blocked or out of service today, so no key card can open it */
    public boolean isRoomBlocked(Long propertyId, Long roomId) {
        return roomsContextFacade.isRoomBlockedOn(roomId, propertyClock.today());
    }
}
