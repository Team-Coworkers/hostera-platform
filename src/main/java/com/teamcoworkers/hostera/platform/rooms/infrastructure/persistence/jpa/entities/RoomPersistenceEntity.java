package com.teamcoworkers.hostera.platform.rooms.infrastructure.persistence.jpa.entities;

import com.teamcoworkers.hostera.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** JPA persistence model of rooms. */
@Entity
@Table(name = "rooms")
@Getter
@Setter
@NoArgsConstructor
public class RoomPersistenceEntity extends AuditableAbstractPersistenceEntity {
    /** Value of the status column of the first releases, when a room kept a status of its own. */
    public static final String LEGACY_STATUS = "available";

    @Column(nullable = false)
    private Long propertyId;

    @Column(nullable = false, length = 20)
    private String roomNumber;

    @Column(nullable = false)
    private Long roomTypeId;

    private Integer floor;

    /**
     * Status column of the first releases. The status of a room now comes from its bookings and
     * status periods; the column is still written so databases created by those releases accept
     * new rows.
     */
    @Column(name = "status", nullable = false, length = 20)
    private String legacyStatus = LEGACY_STATUS;
}
