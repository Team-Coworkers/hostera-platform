package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.assemblers;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;
import com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities.RatePlanPersistenceEntity;

import java.util.ArrayList;
import java.util.List;

/** Maps rate plans between the domain and the JPA persistence model. */
public final class RatePlanPersistenceAssembler {
    private RatePlanPersistenceAssembler() {
    }

    public static RatePlan toDomainFromPersistence(RatePlanPersistenceEntity entity) {
        var services = entity.getServices() == null || entity.getServices().isEmpty()
                ? List.of(IncludedServices.fromValue(entity.getLegacyIncludedService()))
                : entity.getServices().stream().map(IncludedServices::fromValue).toList();
        var policy = entity.getCancellationPolicy() == null || entity.getCancellationPolicy().isBlank()
                ? null : entity.getCancellationPolicy();
        return RatePlan.reconstitute(entity.getId(), entity.getPropertyId(), entity.getName(),
                entity.isRefundable() && policy != null, policy, services, new ArrayList<>(entity.getRoomTypeIds()),
                ActivationStatus.fromValue(entity.getStatus()));
    }

    public static RatePlanPersistenceEntity toPersistenceFromDomain(RatePlan ratePlan) {
        var entity = new RatePlanPersistenceEntity();
        if (ratePlan.getId() != null) entity.setId(ratePlan.getId());
        entity.setPropertyId(ratePlan.getPropertyId());
        entity.setName(ratePlan.getName());
        entity.setRoomTypeIds(new ArrayList<>(ratePlan.getRoomTypeIds()));
        entity.setServices(new ArrayList<>(ratePlan.getIncludedServices().stream().map(IncludedServices::value).toList()));
        entity.setLegacyIncludedService(ratePlan.getIncludedServices().getFirst().value());
        entity.setRefundable(ratePlan.isRefundable());
        entity.setCancellationPolicy(ratePlan.getCancellationPolicy() == null ? "" : ratePlan.getCancellationPolicy());
        entity.setStatus(ratePlan.getStatus().value());
        return entity;
    }
}
