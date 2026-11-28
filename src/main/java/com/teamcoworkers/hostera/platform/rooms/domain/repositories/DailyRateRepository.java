package com.teamcoworkers.hostera.platform.rooms.domain.repositories;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;

import java.time.LocalDate;
import java.util.List;

/** Domain repository of {@link DailyRate} aggregates. */
public interface DailyRateRepository {
    /** @return the daily rates of the property, limited to the nights from the start to the end date when they are given */
    List<DailyRate> findAllByPropertyIdAndPeriod(Long propertyId, LocalDate startDate, LocalDate endDate);
    List<DailyRate> findAllByRatePlanIdAndRoomTypeIdAndPeriod(Long ratePlanId, Long roomTypeId, LocalDate startDate, LocalDate endDate);
    List<DailyRate> findAllByRoomTypeId(Long roomTypeId);
    DailyRate save(DailyRate dailyRate);
    void delete(DailyRate dailyRate);
    long count();
}
