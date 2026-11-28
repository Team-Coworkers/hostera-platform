package com.teamcoworkers.hostera.platform.bookings.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.acl.AccessControlContextFacade;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/** What the bookings context asks the access control context about the key cards of a stay. */
@Service
public class ExternalGuestKeyCardService {
    private final AccessControlContextFacade accessControlContextFacade;

    public ExternalGuestKeyCardService(AccessControlContextFacade accessControlContextFacade) {
        this.accessControlContextFacade = accessControlContextFacade;
    }

    /** The key cards that were issued, or the code of the error when none was. */
    public record KeyCardsIssue(List<Long> keyCardIds, String errorCode) {
    }

    public KeyCardsIssue issueGuestKeyCards(Booking booking, Instant validFrom, Instant validUntil, List<String> cardIds, Long issuedBy) {
        var issue = accessControlContextFacade.issueGuestKeyCards(booking.getPropertyId(), booking.getId(), booking.getCode(),
                booking.getRoomId(), booking.getGuest().name(), validFrom, validUntil, cardIds, issuedBy);
        return new KeyCardsIssue(issue.credentialIds(), issue.errorCode());
    }

    public int endGuestKeyCards(Long bookingId, Instant endAt) {
        return accessControlContextFacade.endGuestKeyCards(bookingId, endAt);
    }
}
