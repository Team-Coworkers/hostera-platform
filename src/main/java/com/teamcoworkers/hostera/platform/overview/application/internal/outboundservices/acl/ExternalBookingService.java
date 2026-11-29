package com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.bookings.interfaces.acl.BookingsContextFacade;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.PaymentFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.StayFact;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** What the overview context reads from the bookings context: the stays and the payments of a property. */
@Service("overviewExternalBookingService")
public class ExternalBookingService {
    private final BookingsContextFacade bookingsContextFacade;

    public ExternalBookingService(BookingsContextFacade bookingsContextFacade) {
        this.bookingsContextFacade = bookingsContextFacade;
    }

    /** @return the bookings of the property, with any status, whose stay touches a day from the start to the end date */
    public List<StayFact> fetchStays(Long propertyId, LocalDate from, LocalDate to) {
        return bookingsContextFacade.fetchBookingsInPeriod(propertyId, from, to).stream()
                .map(booking -> new StayFact(booking.id(), booking.code(), booking.status(), booking.guestName(), booking.roomId(),
                        booking.checkInDate(), booking.checkOutDate()))
                .toList();
    }

    /** @return the payments of the property received from the start, included, to the end, excluded */
    public List<PaymentFact> fetchPayments(Long propertyId, Instant from, Instant to) {
        return bookingsContextFacade.fetchPayments(propertyId, from, to).stream()
                .map(payment -> new PaymentFact(payment.bookingId(), payment.roomId(), payment.amount()))
                .toList();
    }
}
