package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessResult;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.DenialReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.HolderType;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.time.Instant;

/**
 * Access event aggregate root: a card presented at a reader, granted or denied. The decision is
 * taken from the credential of the card when the event is recorded, and never changes.
 */
@Getter
public class AccessEvent extends AbstractDomainAggregateRoot<AccessEvent> {
    private Long id;
    private Long propertyId;
    private Instant occurredAt;
    private Long credentialId;
    private String cardId;
    private String holderName;
    private HolderType holderType;
    private AccessPoint accessPoint;
    private Long roomId;
    private AccessResult result;
    private DenialReason denialReason;

    private AccessEvent() {
    }

    /**
     * Records a card presented at a reader. A room door reader reports its room; for the other
     * readers the event keeps the room that a guest key card opens.
     */
    public static AccessEvent record(Credential credential, AccessPoint accessPoint, Long roomId, Instant occurredAt) {
        if (credential == null) throw new IllegalArgumentException("The credential is required");
        if (accessPoint == null) throw new IllegalArgumentException("The access point is required");
        if (occurredAt == null) throw new IllegalArgumentException("The moment is required");
        if (roomId != null && roomId <= 0) throw new IllegalArgumentException("Room id must be a positive number");
        if (accessPoint == AccessPoint.ROOM_DOOR && roomId == null)
            throw new IllegalArgumentException("A room door reader must report its room");
        var event = new AccessEvent();
        event.propertyId = credential.getPropertyId();
        event.occurredAt = occurredAt;
        event.credentialId = credential.getId();
        event.cardId = credential.getCardId().value();
        event.holderName = credential.getHolderName();
        event.holderType = credential.isGuestKeyCard() ? HolderType.GUEST : HolderType.STAFF;
        event.accessPoint = accessPoint;
        event.roomId = roomId != null ? roomId : credential.getRoomId();
        event.denialReason = credential.denialReasonAt(accessPoint, roomId, occurredAt).orElse(null);
        event.result = event.denialReason == null ? AccessResult.GRANTED : AccessResult.DENIED;
        return event;
    }

    public static AccessEvent reconstitute(Long id, Long propertyId, Instant occurredAt, Long credentialId, String cardId,
                                           String holderName, HolderType holderType, AccessPoint accessPoint, Long roomId,
                                           AccessResult result, DenialReason denialReason) {
        var event = new AccessEvent();
        event.id = id;
        event.propertyId = propertyId;
        event.occurredAt = occurredAt;
        event.credentialId = credentialId;
        event.cardId = cardId;
        event.holderName = holderName;
        event.holderType = holderType;
        event.accessPoint = accessPoint;
        event.roomId = roomId;
        event.result = result;
        event.denialReason = result == AccessResult.GRANTED ? null : denialReason;
        return event;
    }
}
