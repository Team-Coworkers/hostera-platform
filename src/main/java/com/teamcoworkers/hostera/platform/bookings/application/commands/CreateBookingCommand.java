package com.teamcoworkers.hostera.platform.bookings.application.commands;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.GuestDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.StayDetails;

/** Creates a pending booking priced from the daily rates of its rate plan. */
public record CreateBookingCommand(Long propertyId, GuestDetails guest, StayDetails stay, String guestRequest, boolean notifyGuest) {
}
