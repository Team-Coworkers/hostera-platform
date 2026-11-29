package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.repositories;

import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.DailyRatePersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DailyRatePersistenceRepository extends JpaRepository<DailyRatePersistenceEntity, Long> {
    List<DailyRatePersistenceEntity> findAllByPropertyIdOrderByRateDateAscIdAsc(Long propertyId);
    List<DailyRatePersistenceEntity> findAllByPropertyIdAndRateDateBetweenOrderByRateDateAscIdAsc(Long propertyId, LocalDate startDate, LocalDate endDate);
    List<DailyRatePersistenceEntity> findAllByRatePlanIdAndRoomTypeIdAndRateDateBetweenOrderByRateDateAsc(Long ratePlanId, Long roomTypeId, LocalDate startDate, LocalDate endDate);
    List<DailyRatePersistenceEntity> findAllByRoomTypeId(Long roomTypeId);
}
