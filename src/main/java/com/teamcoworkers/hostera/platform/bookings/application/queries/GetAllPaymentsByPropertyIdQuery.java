package com.teamcoworkers.hostera.platform.bookings.application.queries;

/** Payments of a property, the newest first. */
public record GetAllPaymentsByPropertyIdQuery(Long propertyId) {
}
