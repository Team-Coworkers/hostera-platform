package com.teamcoworkers.hostera.platform.bookings.application.commands;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.GuestDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.StayDetails;

/** Changes the guest and the stay of a pending or confirmed booking; a change of room type, rate plan or dates prices it again. */
public record UpdateBookingCommand(Long bookingId, GuestDetails guest, StayDetails stay, String guestRequest, Integer expectedVersion) {
}
