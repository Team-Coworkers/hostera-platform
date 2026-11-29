package com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * The booking that a message talks about, as the communications context reads it from the other
 * contexts.
 *
 * @param status            status of the booking as the clients see it, such as {@code confirmed}
 * @param preferredLanguage language that the guest chose for the booking, {@code en} or {@code es}
 * @param roomNumber        number of the room, or an empty text when it is not known
 */
public record GuestStay(Long bookingId, Long propertyId, String bookingCode, String status, String guestName, String guestEmail,
                        String preferredLanguage, String propertyName, String roomNumber, LocalDate checkInDate,
                        LocalDate checkOutDate) {
    public GuestStay {
        if (bookingId == null || propertyId == null) throw new IllegalArgumentException("The booking and its property are required");
        if (guestEmail == null || guestEmail.isBlank()) throw new IllegalArgumentException("The guest email is required");
        if (checkInDate == null || checkOutDate == null) throw new IllegalArgumentException("The stay dates are required");
        propertyName = propertyName == null ? "" : propertyName.trim();
        roomNumber = roomNumber == null ? "" : roomNumber.trim();
    }

    /** @return the nights of the stay */
    public long nights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }
}
