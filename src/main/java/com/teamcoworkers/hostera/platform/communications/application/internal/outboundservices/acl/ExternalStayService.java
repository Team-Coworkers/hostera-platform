package com.teamcoworkers.hostera.platform.communications.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.bookings.interfaces.acl.BookingsContextFacade;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.GuestStay;
import com.teamcoworkers.hostera.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import com.teamcoworkers.hostera.platform.rooms.interfaces.acl.RoomsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * What the communications context reads from the other contexts to write a message: the booking,
 * the name of its property and the number of its room.
 */
@Service("communicationsExternalStayService")
public class ExternalStayService {
    private final BookingsContextFacade bookingsContextFacade;
    private final RoomsContextFacade roomsContextFacade;
    private final OrganizationsContextFacade organizationsContextFacade;

    public ExternalStayService(BookingsContextFacade bookingsContextFacade, RoomsContextFacade roomsContextFacade,
                               OrganizationsContextFacade organizationsContextFacade) {
        this.bookingsContextFacade = bookingsContextFacade;
        this.roomsContextFacade = roomsContextFacade;
        this.organizationsContextFacade = organizationsContextFacade;
    }

    /** @return the stay of the booking, or empty when the booking does not exist */
    public Optional<GuestStay> fetchStay(Long bookingId) {
        return bookingsContextFacade.fetchBooking(bookingId).map(booking -> new GuestStay(booking.id(), booking.propertyId(),
                booking.code(), booking.status(), booking.guestName(), booking.guestEmail(), booking.preferredLanguage(),
                organizationsContextFacade.fetchPropertySummary(booking.propertyId()).map(property -> property.name()).orElse(""),
                roomsContextFacade.fetchRoom(booking.roomId()).map(room -> room.number()).orElse(""),
                booking.checkInDate(), booking.checkOutDate()));
    }
}
