package com.teamcoworkers.hostera.platform.bookings.application.queries;

/** Payments of a booking, the oldest first. */
public record GetAllPaymentsByBookingIdQuery(Long bookingId) {
}
