package com.teamcoworkers.hostera.platform.communications.domain.repositories;

import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;

import java.util.List;

/** Domain repository of {@link GuestMessage} aggregates. */
public interface GuestMessageRepository {
    /** @return the messages of the booking, the newest first */
    List<GuestMessage> findAllByBookingId(Long bookingId);
    GuestMessage save(GuestMessage guestMessage);
    long count();
}
