package com.teamcoworkers.hostera.platform.overview.application.queries;

import java.time.LocalDate;

/**
 * Overview of a property over a period.
 *
 * @param from first day of the period, or {@code null} for the default period
 * @param to   last day of the period, or {@code null} for the default period
 */
public record GetPropertyOverviewQuery(Long propertyId, LocalDate from, LocalDate to) {
}
