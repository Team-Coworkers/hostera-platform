package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * The stay that a booking sells: the room of a room type, under a rate plan, for the nights from
 * the check-in date until the day before the check-out date.
 */
public record StayDetails(LocalDate checkInDate, LocalDate checkOutDate, int guests, Long roomTypeId, Long roomId, Long ratePlanId) {
    public static final int MAX_NIGHTS = 365;
    public static final int MAX_GUESTS = 12;

    public StayDetails {
        if (checkInDate == null || checkOutDate == null) throw new IllegalArgumentException("The stay dates are required");
        var nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (nights < 1 || nights > MAX_NIGHTS)
            throw new IllegalArgumentException("A stay covers from 1 to %d nights".formatted(MAX_NIGHTS));
        if (guests < 1 || guests > MAX_GUESTS) throw new IllegalArgumentException("A stay hosts from 1 to %d guests".formatted(MAX_GUESTS));
        if (roomTypeId == null || roomTypeId <= 0 || roomId == null || roomId <= 0 || ratePlanId == null || ratePlanId <= 0)
            throw new IllegalArgumentException("The room type, room and rate plan are required");
    }

    /** @return whether the dates are a valid stay */
    public static boolean areValidDates(LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null) return false;
        var nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        return nights >= 1 && nights <= MAX_NIGHTS;
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    /** @return whether the stay is priced the same way: same room type, rate plan and dates */
    public boolean hasSamePricingAs(StayDetails other) {
        return roomTypeId.equals(other.roomTypeId) && ratePlanId.equals(other.ratePlanId)
                && checkInDate.equals(other.checkInDate) && checkOutDate.equals(other.checkOutDate);
    }
}
