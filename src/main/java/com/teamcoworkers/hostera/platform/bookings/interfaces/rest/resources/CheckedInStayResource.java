package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** A booking that was checked in, with the credentials of its key cards. */
@Schema(name = "CheckedInStay")
public record CheckedInStayResource(
        BookingResource booking,
        List<Long> keyCardIds) {
}
