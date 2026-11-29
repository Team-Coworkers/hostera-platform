package com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Facts that the overview reads from the other bounded contexts. The overview never changes them:
 * it only counts and adds them up.
 */
public final class OverviewFacts {
    private OverviewFacts() {
    }

    /** A room of the property and its status today, such as {@code occupied} or {@code needs-cleaning}. */
    public record RoomFact(Long roomId, String number, String statusToday) {
    }

    /** A booking of the property, with its status as the clients see it, such as {@code checked-in}. */
    public record StayFact(Long bookingId, String code, String status, String guestName, Long roomId, LocalDate checkInDate,
                           LocalDate checkOutDate) {
        /** @return whether the stay holds, or held, its room: it is not cancelled or a no-show */
        public boolean occupiesRoom() {
            return switch (status) {
                case "pending", "confirmed", "checked-in", "checked-out" -> true;
                default -> false;
            };
        }

        /** @return whether the room is occupied on the night that starts on the date */
        public boolean coversNight(LocalDate date) {
            return !date.isBefore(checkInDate) && date.isBefore(checkOutDate);
        }

        /** @return whether the guest is expected, or already arrived, on the date */
        public boolean arrivesOn(LocalDate date) {
            return checkInDate.equals(date) && ("pending".equals(status) || "confirmed".equals(status) || "checked-in".equals(status));
        }
    }

    /** Money received for a booking of a room. */
    public record PaymentFact(Long bookingId, Long roomId, BigDecimal amount) {
    }
}
