package com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Moves the dates of the demonstration seed to the day the platform starts. The seed files were
 * written as if today were {@link #SEED_TODAY}; every date in them is moved by the days between
 * that day and today in the time zone of the properties, so the demo always shows arrivals,
 * stays and departures around the current day.
 */
@Component
public class SeedCalendar {
    /** Day the seed files take as today. */
    public static final LocalDate SEED_TODAY = LocalDate.of(2026, 10, 6);

    private final PropertyClock propertyClock;

    public SeedCalendar(PropertyClock propertyClock) {
        this.propertyClock = propertyClock;
    }

    /** Days between the day of the seed files and today. */
    public long offsetDays() {
        return ChronoUnit.DAYS.between(SEED_TODAY, propertyClock.today());
    }

    public LocalDate shift(LocalDate date) {
        return date == null ? null : date.plusDays(offsetDays());
    }

    public Instant shift(Instant instant) {
        return instant == null ? null : instant.plus(Duration.ofDays(offsetDays()));
    }
}
