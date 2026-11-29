package com.teamcoworkers.hostera.platform.bookings.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.rooms.interfaces.acl.RoomsContextFacade;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/** What the bookings context asks and tells the rooms context. */
@Service("bookingsExternalRoomService")
public class ExternalRoomService {
    private final RoomsContextFacade roomsContextFacade;

    public ExternalRoomService(RoomsContextFacade roomsContextFacade) {
        this.roomsContextFacade = roomsContextFacade;
    }

    public Optional<RoomsContextFacade.RoomSummary> fetchRoom(Long roomId) {
        return roomsContextFacade.fetchRoom(roomId);
    }

    public Optional<RoomsContextFacade.RoomTypeSummary> fetchRoomType(Long roomTypeId) {
        return roomsContextFacade.fetchRoomType(roomTypeId);
    }

    public Optional<RoomsContextFacade.RatePlanSummary> fetchRatePlan(Long ratePlanId) {
        return roomsContextFacade.fetchRatePlan(ratePlanId);
    }

    public Optional<BigDecimal> quoteStay(Long roomTypeId, Long ratePlanId, LocalDate checkInDate, LocalDate checkOutDate) {
        return roomsContextFacade.quoteStay(roomTypeId, ratePlanId, checkInDate, checkOutDate);
    }

    /** @return whether a Blocked or Out of service status covers the room on a night of the stay */
    public boolean isRoomOutOfOrder(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        return roomsContextFacade.hasBookingBlockingStatus(roomId, checkInDate, checkOutDate.minusDays(1));
    }

    public boolean markRoomForCleaning(Long roomId, LocalDate date, String bookingCode) {
        return roomsContextFacade.markRoomForCleaning(roomId, date, "Check-out of " + bookingCode);
    }
}
