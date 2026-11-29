package com.teamcoworkers.hostera.platform.rooms.domain.repositories;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;

import java.util.List;
import java.util.Optional;

/** Domain repository of {@link RatePlan} aggregates. */
public interface RatePlanRepository {
    Optional<RatePlan> findById(Long id);
    List<RatePlan> findAllByPropertyId(Long propertyId);
    boolean existsById(Long id);
    boolean existsByPropertyIdAndNameAndIdIsNot(Long propertyId, String name, Long excludedRatePlanId);
    /** @return whether a rate plan lists the room type explicitly */
    boolean existsByRoomTypeId(Long roomTypeId);
    RatePlan save(RatePlan ratePlan);
    long count();
}
