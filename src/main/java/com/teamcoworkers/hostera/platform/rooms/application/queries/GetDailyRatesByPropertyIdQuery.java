package com.teamcoworkers.hostera.platform.rooms.application.queries;

import java.time.LocalDate;

/** Daily rates of a property, optionally limited to the nights from the start to the end date. */
public record GetDailyRatesByPropertyIdQuery(Long propertyId, LocalDate startDate, LocalDate endDate) {
}
