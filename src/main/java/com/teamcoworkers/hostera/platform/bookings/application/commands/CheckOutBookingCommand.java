package com.teamcoworkers.hostera.platform.bookings.application.commands;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.RoomCondition;

/** Checks out a paid booking, ends its key cards and leaves the room for housekeeping. */
public record CheckOutBookingCommand(Long bookingId, RoomCondition roomCondition, String departureNote, Long operatorId, Integer expectedVersion) {
}
