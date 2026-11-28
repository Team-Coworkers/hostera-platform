package com.teamcoworkers.hostera.platform.shared.infrastructure.time;

import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * {@link PropertyClock} in the time zone set in {@code app.time-zone}, {@code America/Lima} by default.
 * It reads the instant from the {@link Clock} bean, so tests can fix the current day.
 */
@Component
public class ZonedPropertyClock implements PropertyClock {
    private final Clock clock;
    private final ZoneId zone;

    public ZonedPropertyClock(Clock clock, @Value("${app.time-zone:America/Lima}") String timeZone) {
        this.clock = clock;
        this.zone = ZoneId.of(timeZone);
    }

    @Override
    public Instant now() {
        return clock.instant();
    }

    @Override
    public LocalDate today() {
        return LocalDate.ofInstant(clock.instant(), zone);
    }

    @Override
    public OffsetDateTime atLocalTime(LocalDate date, LocalTime time) {
        return date.atTime(time).atZone(zone).toOffsetDateTime();
    }

    @Override
    public ZoneId zone() {
        return zone;
    }
}
