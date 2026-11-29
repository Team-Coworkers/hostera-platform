package com.teamcoworkers.hostera.platform.bookings.application.queries;

import java.util.Collection;

/** Paid amount of each booking. */
public record GetPaidAmountsByBookingIdsQuery(Collection<Long> bookingIds) {
}
