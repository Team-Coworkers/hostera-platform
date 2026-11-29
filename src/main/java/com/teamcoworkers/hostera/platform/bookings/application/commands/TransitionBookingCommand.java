package com.teamcoworkers.hostera.platform.bookings.application.commands;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.CancellationReason;

/** Confirms, cancels, marks as a no-show or restores a booking. */
public record TransitionBookingCommand(Long bookingId, BookingStatus targetStatus, Long operatorId, CancellationReason cancellationReason, String cancellationNote, Integer expectedVersion) {
}
