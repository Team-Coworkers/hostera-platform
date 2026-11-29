package com.teamcoworkers.hostera.platform.bookings.domain.model.events;

/**
 * A booking was created.
 *
 * @param notifyGuest whether the guest should receive the confirmation of the booking
 */
public record BookingCreatedEvent(Long bookingId, boolean notifyGuest) {
}
