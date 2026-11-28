package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/** A booking that was checked out. */
@Schema(name = "CheckedOutStay")
public record CheckedOutStayResource(
        BookingResource booking,
        int endedKeyCards,
        boolean roomMarkedForCleaning) {
}
