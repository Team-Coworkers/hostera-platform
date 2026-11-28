package com.teamcoworkers.hostera.platform.bookings.application.commandservices;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;

import java.util.List;

/** A booking that was checked in, with the credentials of its key cards. */
public record CheckedInStay(Booking booking, List<Long> keyCardIds) {
}
