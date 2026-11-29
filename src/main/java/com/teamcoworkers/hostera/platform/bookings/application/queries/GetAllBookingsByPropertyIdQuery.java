package com.teamcoworkers.hostera.platform.bookings.application.queries;

import com.teamcoworkers.hostera.platform.bookings.domain.model.queries.BookingCriteria;

/** The bookings of a property that match the criteria; all of them, or one page when the page is given. */
public record GetAllBookingsByPropertyIdQuery(BookingCriteria criteria, Integer page, int pageSize) {
}
