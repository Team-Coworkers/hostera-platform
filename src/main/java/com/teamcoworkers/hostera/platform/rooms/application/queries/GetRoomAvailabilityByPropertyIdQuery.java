package com.teamcoworkers.hostera.platform.rooms.application.queries;

import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DayStatus;

import java.time.LocalDate;

/**
 * Status of each room of a property on the {@value #DAYS} days from the start date.
 *
 * @param status when given, only the rooms with this status on the start date
 */
public record GetRoomAvailabilityByPropertyIdQuery(Long propertyId, LocalDate startDate, DayStatus status) {
    public static final int DAYS = 7;
}
