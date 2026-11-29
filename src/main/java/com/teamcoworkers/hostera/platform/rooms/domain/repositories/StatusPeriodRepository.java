package com.teamcoworkers.hostera.platform.rooms.domain.repositories;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;

import java.time.LocalDate;
import java.util.List;

/** Domain repository of {@link StatusPeriod} aggregates. */
public interface StatusPeriodRepository {
    /** @return the periods of the property that overlap the dates, or all of them when the dates are not given */
    List<StatusPeriod> findAllByPropertyIdAndPeriod(Long propertyId, LocalDate from, LocalDate to);
    List<StatusPeriod> findAllByRoomIdAndPeriod(Long roomId, LocalDate startDate, LocalDate endDate);
    List<StatusPeriod> findAllByRoomId(Long roomId);
    StatusPeriod save(StatusPeriod statusPeriod);
    void delete(StatusPeriod statusPeriod);
    long count();
}
