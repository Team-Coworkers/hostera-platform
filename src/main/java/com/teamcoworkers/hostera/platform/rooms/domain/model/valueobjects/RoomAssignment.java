package com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects;

import java.time.LocalDate;

/**
 * A booking that holds a room from its check-in date until the day before its check-out date.
 *
 * @param occupied whether the guest is already checked in
 */
public record RoomAssignment(Long roomId, String bookingCode, LocalDate checkInDate, LocalDate checkOutDate, boolean occupied) {
    public DayStatus dayStatus() {
        return occupied ? DayStatus.OCCUPIED : DayStatus.BOOKED;
    }

    /** @return whether the booking holds the room on the night of the date */
    public boolean covers(LocalDate date) {
        return !checkInDate.isAfter(date) && date.isBefore(checkOutDate);
    }

    /** @return whether the booking holds the room on any day from the start to the end date, both included */
    public boolean overlaps(LocalDate startDate, LocalDate endDate) {
        return !checkInDate.isAfter(endDate) && startDate.isBefore(checkOutDate);
    }
}
