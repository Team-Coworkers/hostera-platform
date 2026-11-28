package com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DateRange;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Status period aggregate root: days, both included, on which a room has an operational status
 * (blocked, out of service or needing cleaning) instead of being available.
 * <p>
 * Setting a status over a range replaces the periods of the room on those days: a period inside
 * the range goes away, and one that crosses it keeps only its days outside the range, which can
 * split it in two.
 * </p>
 */
@Getter
public class StatusPeriod extends AbstractDomainAggregateRoot<StatusPeriod> {
    public static final int MAX_REASON_LENGTH = 240;

    private Long id;
    private Long propertyId;
    private Long roomId;
    private OperationalStatus status;
    private DateRange period;
    private String reason;

    public StatusPeriod(Long propertyId, Long roomId, OperationalStatus status, DateRange period, String reason) {
        if (propertyId == null || propertyId <= 0)
            throw new IllegalArgumentException("Property id must be a positive number");
        if (roomId == null || roomId <= 0) throw new IllegalArgumentException("Room id must be a positive number");
        if (status == null) throw new IllegalArgumentException("Status is required");
        if (period == null) throw new IllegalArgumentException("Start date and end date are required");
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Reason is required");
        if (reason.trim().length() > MAX_REASON_LENGTH)
            throw new IllegalArgumentException("A reason has at most %d characters".formatted(MAX_REASON_LENGTH));
        this.propertyId = propertyId;
        this.roomId = roomId;
        this.status = status;
        this.period = period;
        this.reason = reason.trim();
    }

    public static StatusPeriod reconstitute(Long id, Long propertyId, Long roomId, OperationalStatus status, DateRange period, String reason) {
        var statusPeriod = new StatusPeriod(propertyId, roomId, status, period, reason);
        statusPeriod.id = id;
        return statusPeriod;
    }

    public LocalDate getStartDate() {
        return period.startDate();
    }

    public LocalDate getEndDate() {
        return period.endDate();
    }

    /** @return whether the status keeps new bookings away; a room that needs cleaning can still be booked */
    public boolean preventsBooking() {
        return status.preventsBooking();
    }

    public boolean covers(LocalDate date) {
        return period.covers(date);
    }

    public boolean overlaps(LocalDate startDate, LocalDate endDate) {
        return period.overlaps(new DateRange(startDate, endDate));
    }

    /** @return whether every day of the period is inside the range */
    public boolean isWithin(LocalDate startDate, LocalDate endDate) {
        return !startDate.isAfter(period.startDate()) && !period.endDate().isAfter(endDate);
    }

    /**
     * Gives back the days of the range: the period keeps its days before the range, or else after
     * it. When the range falls strictly inside the period, the days after the range become a new
     * period, which is returned.
     *
     * @throws IllegalStateException when the whole period is inside the range, since then it is removed instead
     */
    public Optional<StatusPeriod> releaseDays(LocalDate startDate, LocalDate endDate) {
        if (!overlaps(startDate, endDate)) return Optional.empty();
        if (isWithin(startDate, endDate))
            throw new IllegalStateException("Releasing the whole period removes it instead of trimming it");
        StatusPeriod remainder = null;
        if (period.endDate().isAfter(endDate) && period.startDate().isBefore(startDate))
            remainder = new StatusPeriod(propertyId, roomId, status, new DateRange(endDate.plusDays(1), period.endDate()), reason);
        period = period.startDate().isBefore(startDate)
                ? new DateRange(period.startDate(), startDate.minusDays(1))
                : new DateRange(endDate.plusDays(1), period.endDate());
        return Optional.ofNullable(remainder);
    }
}
