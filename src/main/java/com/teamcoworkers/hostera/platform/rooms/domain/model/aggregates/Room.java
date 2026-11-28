package com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

/**
 * Room aggregate root: a physical room of a property that belongs to one room type.
 * <p>
 * A room keeps no status of its own: the status of each day comes from the bookings that hold the
 * room and from its status periods, as the availability calendar shows.
 * </p>
 */
@Getter
public class Room extends AbstractDomainAggregateRoot<Room> {
    public static final int MAX_NUMBER_LENGTH = 10;

    private Long id;
    private Long propertyId;
    private String number;
    private Long roomTypeId;
    private Integer floor;

    public Room(Long propertyId, String number, Long roomTypeId, Integer floor) {
        if (propertyId == null || propertyId <= 0)
            throw new IllegalArgumentException("Property id must be a positive number");
        this.propertyId = propertyId;
        updateInformation(number, roomTypeId, floor);
    }

    public static Room reconstitute(Long id, Long propertyId, String number, Long roomTypeId, Integer floor) {
        var room = new Room(propertyId, number, roomTypeId, floor);
        room.id = id;
        return room;
    }

    public Room updateInformation(String number, Long roomTypeId, Integer floor) {
        if (number == null || number.isBlank()) throw new IllegalArgumentException("Room number is required");
        if (number.trim().length() > MAX_NUMBER_LENGTH)
            throw new IllegalArgumentException("A room number has at most %d characters".formatted(MAX_NUMBER_LENGTH));
        if (roomTypeId == null || roomTypeId <= 0)
            throw new IllegalArgumentException("Room type id must be a positive number");
        this.number = number.trim();
        this.roomTypeId = roomTypeId;
        this.floor = floor;
        return this;
    }
}
