package com.teamcoworkers.hostera.platform.accesscontrol.application.commands;

import java.time.Instant;

/** Ends the usable key cards of a booking, as its check-out does. */
public record EndGuestKeyCardsCommand(Long bookingId, Instant endAt) {
}
