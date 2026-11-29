package com.teamcoworkers.hostera.platform.communications.infrastructure.persistence.jpa.repositories;

import com.teamcoworkers.hostera.platform.communications.infrastructure.persistence.jpa.entities.GuestMessagePersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GuestMessagePersistenceRepository extends JpaRepository<GuestMessagePersistenceEntity, Long> {
    List<GuestMessagePersistenceEntity> findAllByBookingIdOrderByRecordedAtDescIdDesc(Long bookingId);
}
