package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.AccessEventResource;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.CredentialResource;

import java.time.Instant;

/** Builds the responses of the access control context. */
public final class AccessControlResourceAssembler {
    private AccessControlResourceAssembler() {
    }

    public static CredentialResource toResource(Credential credential, Instant now) {
        var revocation = credential.getRevocation();
        return new CredentialResource(credential.getId(), credential.getPropertyId(), credential.getCardId().value(),
                credential.getType().value(), credential.statusAt(now).value(), credential.getHolderName(),
                credential.getBookingId(), credential.getBookingCode(), credential.getRoomId(), credential.getStaffMemberId(),
                credential.getScope() == null ? null : credential.getScope().value(), credential.getValidFrom(),
                credential.getValidUntil(), credential.getIssuedAt(), credential.getIssuedBy(),
                revocation == null ? null : revocation.at(), revocation == null ? null : revocation.operatorId(),
                revocation == null ? null : revocation.reason().value(), revocation == null ? null : revocation.note());
    }

    public static AccessEventResource toResource(AccessEvent event) {
        return new AccessEventResource(event.getId(), event.getPropertyId(), event.getOccurredAt(), event.getCredentialId(),
                event.getCardId(), event.getHolderName(), event.getHolderType() == null ? null : event.getHolderType().value(),
                event.getAccessPoint().value(), event.getRoomId(), event.getResult().value(),
                event.getDenialReason() == null ? null : event.getDenialReason().value());
    }
}
