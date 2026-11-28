package com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.bookings.interfaces.acl.BookingsContextFacade;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomAssignment;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** What the rooms context asks the bookings context about the rooms that bookings hold. */
@Service("roomsExternalBookingService")
public class ExternalBookingService {
    private final BookingsContextFacade bookingsContextFacade;

    public ExternalBookingService(BookingsContextFacade bookingsContextFacade) {
        this.bookingsContextFacade = bookingsContextFacade;
    }

    /** @return the active bookings that hold a room of the property on a day from the start to the end date */
    public List<RoomAssignment> fetchRoomAssignments(Long propertyId, LocalDate from, LocalDate to, Long roomId) {
        return bookingsContextFacade.fetchRoomHolds(propertyId, from, to, roomId).stream()
                .map(hold -> new RoomAssignment(hold.roomId(), hold.bookingCode(), hold.checkInDate(), hold.checkOutDate(), hold.checkedIn()))
                .toList();
    }
}
