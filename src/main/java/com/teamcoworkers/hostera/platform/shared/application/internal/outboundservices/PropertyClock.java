package com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Clock of the properties. The rules that depend on the current day, such as when a booking can be
 * checked in or whether a guest arrives today, use the time zone of the properties and not the one
 * of the server.
 */
public interface PropertyClock {
    /** @return the current instant */
    Instant now();

    /** @return the current day in the time zone of the properties */
    LocalDate today();

    /** @return the given day and local time in the time zone of the properties, with its offset */
    OffsetDateTime atLocalTime(LocalDate date, LocalTime time);

    /** @return the time zone of the properties */
    ZoneId zone();
}
