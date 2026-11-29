package com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.util.List;

/**
 * Rate plan aggregate root: the conditions under which a property sells its rooms.
 * <p>
 * Invariants: it has a name, includes at least one service, and a refundable plan has a
 * cancellation policy. An empty list of room types sells every room type of the property. A plan
 * is never deleted: it becomes inactive, so the bookings that used it keep their conditions.
 * </p>
 */
@Getter
public class RatePlan extends AbstractDomainAggregateRoot<RatePlan> {
    private Long id;
    private Long propertyId;
    private String name;
    private List<Long> roomTypeIds;
    private List<IncludedServices> includedServices;
    private boolean refundable;
    private String cancellationPolicy;
    private ActivationStatus status;

    public RatePlan(Long propertyId, String name, boolean refundable, String cancellationPolicy,
                    List<IncludedServices> includedServices, List<Long> roomTypeIds) {
        if (propertyId == null || propertyId <= 0)
            throw new IllegalArgumentException("Property id must be a positive number");
        this.propertyId = propertyId;
        updateConditions(name, refundable, cancellationPolicy, includedServices, roomTypeIds, ActivationStatus.ACTIVE);
    }

    public static RatePlan reconstitute(Long id, Long propertyId, String name, boolean refundable, String cancellationPolicy,
                                        List<IncludedServices> includedServices, List<Long> roomTypeIds,
                                        ActivationStatus status) {
        var ratePlan = new RatePlan(propertyId, name, refundable, cancellationPolicy, includedServices, roomTypeIds);
        ratePlan.id = id;
        ratePlan.status = status == null ? ActivationStatus.ACTIVE : status;
        return ratePlan;
    }

    public RatePlan updateConditions(String name, boolean refundable, String cancellationPolicy,
                                     List<IncludedServices> includedServices, List<Long> roomTypeIds,
                                     ActivationStatus status) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Rate plan name is required");
        if (includedServices == null || includedServices.isEmpty() || includedServices.stream().anyMatch(java.util.Objects::isNull))
            throw new IllegalArgumentException("A rate plan must include at least one service");
        if (status == null) throw new IllegalArgumentException("Rate plan status is required");
        var roomTypes = roomTypeIds == null ? List.<Long>of() : roomTypeIds;
        if (roomTypes.stream().anyMatch(roomTypeId -> roomTypeId == null || roomTypeId <= 0))
            throw new IllegalArgumentException("Room type ids must be positive numbers");
        var policy = cancellationPolicy == null ? "" : cancellationPolicy.trim();
        if (refundable && policy.isEmpty())
            throw new IllegalArgumentException("A refundable rate plan requires a cancellation policy");
        this.name = name.trim();
        this.refundable = refundable;
        this.cancellationPolicy = refundable ? policy : null;
        this.includedServices = includedServices.stream().distinct().toList();
        this.roomTypeIds = roomTypes.stream().distinct().toList();
        this.status = status;
        return this;
    }

    public boolean isActive() {
        return status == ActivationStatus.ACTIVE;
    }

    /** @return whether the plan sells the room type */
    public boolean appliesTo(Long roomTypeId) {
        return roomTypeIds.isEmpty() || roomTypeIds.contains(roomTypeId);
    }
}
