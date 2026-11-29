package com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.repositories;

import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.entities.BookingPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface BookingPersistenceRepository extends JpaRepository<BookingPersistenceEntity, Long>,
        JpaSpecificationExecutor<BookingPersistenceEntity> {
    @Query("select b.code from BookingPersistenceEntity b where b.propertyId = :propertyId")
    List<String> findCodesByPropertyId(@Param("propertyId") Long propertyId);

    @Query("""
            select count(b) > 0 from BookingPersistenceEntity b
            where b.roomId = :roomId and b.status in :statuses and b.checkInDate < :checkOutDate and :checkInDate < b.checkOutDate
              and (:excludedId is null or b.id <> :excludedId)""")
    boolean existsRoomHold(@Param("roomId") Long roomId, @Param("checkInDate") LocalDate checkInDate,
                           @Param("checkOutDate") LocalDate checkOutDate, @Param("excludedId") Long excludedId,
                           @Param("statuses") Collection<String> statuses);

    @Query("""
            select b from BookingPersistenceEntity b
            where b.propertyId = :propertyId and b.status in :statuses and b.roomId is not null
              and b.checkInDate <= :to and b.checkOutDate > :from
            order by b.roomId, b.checkInDate""")
    List<BookingPersistenceEntity> findRoomHolds(@Param("propertyId") Long propertyId, @Param("from") LocalDate from,
                                                 @Param("to") LocalDate to, @Param("statuses") Collection<String> statuses);
}
