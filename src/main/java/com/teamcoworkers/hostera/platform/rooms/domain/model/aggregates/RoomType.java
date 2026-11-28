package com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.NightlyRate;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

/**
 * Room type aggregate root: the kind of room a property sells, with its capacity, beds and the base
 * nightly rate that applies on nights without a daily rate. An inactive type keeps its rooms but
 * takes no new ones.
 */
@Getter
public class RoomType extends AbstractDomainAggregateRoot<RoomType> {
    public static final int MAX_CAPACITY = 12;

    private Long id;
    private Long propertyId;
    private String name;
    private Integer capacity;
    private String bedConfiguration;
    private NightlyRate baseNightlyRate;
    private ActivationStatus status;

    public RoomType(Long propertyId, String name, Integer capacity, String bedConfiguration, NightlyRate baseNightlyRate) {
        if (propertyId == null || propertyId <= 0)
            throw new IllegalArgumentException("Property id must be a positive number");
        this.propertyId = propertyId;
        updateInformation(name, capacity, bedConfiguration, baseNightlyRate, ActivationStatus.ACTIVE);
    }

    public static RoomType reconstitute(Long id, Long propertyId, String name, Integer capacity, String bedConfiguration,
                                        NightlyRate baseNightlyRate, ActivationStatus status) {
        var roomType = new RoomType(propertyId, name, capacity, bedConfiguration, baseNightlyRate);
        roomType.id = id;
        roomType.status = status == null ? ActivationStatus.ACTIVE : status;
        return roomType;
    }

    public RoomType updateInformation(String name, Integer capacity, String bedConfiguration, NightlyRate baseNightlyRate,
                                      ActivationStatus status) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Room type name is required");
        if (capacity == null || capacity < 1 || capacity > MAX_CAPACITY)
            throw new IllegalArgumentException("Capacity must be between 1 and %d guests".formatted(MAX_CAPACITY));
        if (bedConfiguration == null || bedConfiguration.isBlank())
            throw new IllegalArgumentException("Bed configuration is required");
        if (baseNightlyRate == null) throw new IllegalArgumentException("Base nightly rate is required");
        if (status == null) throw new IllegalArgumentException("Room type status is required");
        this.name = name.trim();
        this.capacity = capacity;
        this.bedConfiguration = bedConfiguration.trim();
        this.baseNightlyRate = baseNightlyRate;
        this.status = status;
        return this;
    }

    public boolean isActive() {
        return status == ActivationStatus.ACTIVE;
    }
}
