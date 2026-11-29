package com.teamcoworkers.hostera.platform.bookings.application.commandservices;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;

/** A booking that was checked out, with how many key cards ended and whether its room was marked for cleaning. */
public record CheckedOutStay(Booking booking, int endedKeyCards, boolean roomMarkedForCleaning) {
}
