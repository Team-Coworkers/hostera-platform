package com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.NightlyRate;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.time.LocalDate;

/**
 * Daily rate aggregate root: the price of one night of a room type under a rate plan. A night
 * without a daily rate costs the base nightly rate of the room type.
 */
@Getter
public class DailyRate extends AbstractDomainAggregateRoot<DailyRate> {
    private Long id;
    private Long propertyId;
    private Long ratePlanId;
    private Long roomTypeId;
    private LocalDate date;
    private NightlyRate amount;

    public DailyRate(Long propertyId, Long ratePlanId, Long roomTypeId, LocalDate date, NightlyRate amount) {
        if (propertyId == null || propertyId <= 0)
            throw new IllegalArgumentException("Property id must be a positive number");
        if (ratePlanId == null || ratePlanId <= 0)
            throw new IllegalArgumentException("Rate plan id must be a positive number");
        if (roomTypeId == null || roomTypeId <= 0)
            throw new IllegalArgumentException("Room type id must be a positive number");
        if (date == null) throw new IllegalArgumentException("Date is required");
        this.propertyId = propertyId;
        this.ratePlanId = ratePlanId;
        this.roomTypeId = roomTypeId;
        this.date = date;
        changeAmount(amount);
    }

    public static DailyRate reconstitute(Long id, Long propertyId, Long ratePlanId, Long roomTypeId, LocalDate date, NightlyRate amount) {
        var dailyRate = new DailyRate(propertyId, ratePlanId, roomTypeId, date, amount);
        dailyRate.id = id;
        return dailyRate;
    }

    public DailyRate changeAmount(NightlyRate amount) {
        if (amount == null) throw new IllegalArgumentException("Amount is required");
        this.amount = amount;
        return this;
    }
}
