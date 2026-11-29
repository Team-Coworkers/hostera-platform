package com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Stream;

/**
 * Days that an overview covers, from the {@code from} to the {@code to} date, both included. Each
 * day counts as one night of the rooms.
 */
public record ReportingPeriod(LocalDate from, LocalDate to) {
    /** Longest period of an overview, in days. */
    public static final int MAX_DAYS = 366;
    /** Days of the period when the client does not send it. */
    public static final int DEFAULT_DAYS = 7;

    public ReportingPeriod {
        if (from == null || to == null) throw new IllegalArgumentException("The period needs a start and an end date");
        if (to.isBefore(from)) throw new IllegalArgumentException("The start of the period must not be after its end");
        if (ChronoUnit.DAYS.between(from, to) + 1 > MAX_DAYS)
            throw new IllegalArgumentException("A period covers at most %d days".formatted(MAX_DAYS));
    }

    /**
     * @return the period of the dates that the client sent: a missing end is {@value #DEFAULT_DAYS}
     * days after the start, a missing start is that many days before the end, and without both it
     * is the last {@value #DEFAULT_DAYS} days up to today
     */
    public static ReportingPeriod of(LocalDate from, LocalDate to, LocalDate today) {
        if (from == null && to == null) return new ReportingPeriod(today.minusDays(DEFAULT_DAYS - 1L), today);
        if (from == null) return new ReportingPeriod(to.minusDays(DEFAULT_DAYS - 1L), to);
        if (to == null) return new ReportingPeriod(from, from.plusDays(DEFAULT_DAYS - 1L));
        return new ReportingPeriod(from, to);
    }

    /** @return the number of days, or nights, of the period */
    public int days() {
        return (int) ChronoUnit.DAYS.between(from, to) + 1;
    }

    /** @return every date of the period, in order */
    public List<LocalDate> dates() {
        return Stream.iterate(from, date -> !date.isAfter(to), date -> date.plusDays(1)).toList();
    }
}
