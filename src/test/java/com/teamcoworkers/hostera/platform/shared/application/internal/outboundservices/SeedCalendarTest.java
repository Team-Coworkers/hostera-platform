package com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SeedCalendarTest {
    private final SeedCalendar calendar = new SeedCalendar(clockAt(LocalDate.of(2026, 11, 28)));

    private static PropertyClock clockAt(LocalDate today) {
        var clock = mock(PropertyClock.class);
        when(clock.today()).thenReturn(today);
        return clock;
    }

    @Test
    void movesTheSeedDayToToday() {
        assertThat(calendar.offsetDays()).isEqualTo(53);
        assertThat(calendar.shift(SeedCalendar.SEED_TODAY)).isEqualTo(LocalDate.of(2026, 11, 28));
    }

    @Test
    void movesInstantsByTheSameDays() {
        assertThat(calendar.shift(Instant.parse("2026-10-06T15:00:00Z"))).isEqualTo(Instant.parse("2026-11-28T15:00:00Z"));
    }

    @Test
    void keepsMissingDates() {
        assertThat(calendar.shift((LocalDate) null)).isNull();
        assertThat(calendar.shift((Instant) null)).isNull();
    }
}
