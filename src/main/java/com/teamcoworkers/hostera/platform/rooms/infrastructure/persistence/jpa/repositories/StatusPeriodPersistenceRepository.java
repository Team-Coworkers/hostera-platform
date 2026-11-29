package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.repositories;

import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.StatusPeriodPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StatusPeriodPersistenceRepository extends JpaRepository<StatusPeriodPersistenceEntity, Long> {
    List<StatusPeriodPersistenceEntity> findAllByPropertyIdOrderByStartDateAscIdAsc(Long propertyId);
    List<StatusPeriodPersistenceEntity> findAllByRoomIdOrderByStartDateAscIdAsc(Long roomId);
    /** Periods of the room that start on or before the end date and end on or after the start date. */
    List<StatusPeriodPersistenceEntity> findAllByRoomIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateAsc(Long roomId, LocalDate endDate, LocalDate startDate);
}
