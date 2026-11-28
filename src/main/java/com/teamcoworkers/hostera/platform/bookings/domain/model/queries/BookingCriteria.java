package com.teamcoworkers.hostera.platform.bookings.domain.model.queries;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;

import java.time.LocalDate;

/**
 * Filters of the bookings of a property; each one is ignored when it is {@code null}. A stay
 * matches {@code from} when it leaves after it, and {@code to} when it arrives on or before it.
 *
 * @param search part of the guest name or of the booking code
 */
public record BookingCriteria(Long propertyId, BookingStatus status, Long roomId, LocalDate from, LocalDate to, String search) {
}
