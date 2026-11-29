package com.teamcoworkers.hostera.platform.bookings.application.commandservices;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;

import java.util.List;

/** Bookings of one page and the number of bookings that match the criteria. */
public record BookingPage(List<Booking> bookings, long totalCount) {
}
