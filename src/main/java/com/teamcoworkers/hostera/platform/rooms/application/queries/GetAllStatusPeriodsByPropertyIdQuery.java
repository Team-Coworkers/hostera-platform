package com.teamcoworkers.hostera.platform.rooms.application.queries;

import java.time.LocalDate;

/** Status periods of a property, optionally limited to those that overlap the dates. */
public record GetAllStatusPeriodsByPropertyIdQuery(Long propertyId, LocalDate from, LocalDate to) {
}
