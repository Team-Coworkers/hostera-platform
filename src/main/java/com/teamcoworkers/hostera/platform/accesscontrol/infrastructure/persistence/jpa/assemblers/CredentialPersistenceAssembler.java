package com.teamcoworkers.hostera.platform.accesscontrol.infrastructure.persistence.jpa.assemblers;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialType;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.Revocation;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.RevocationReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.StaffScope;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
import com.teamcoworkers.hostera.platform.accesscontrol.infrastructure.persistence.jpa.entities.CredentialPersistenceEntity;

/**
 * Maps credentials between the domain and the JPA persistence model. The operators are stored as
 * the id of the staff member; the history of the first releases kept a name instead, which is read
 * as no operator.
 */
public final class CredentialPersistenceAssembler {
    private CredentialPersistenceAssembler() {
    }

    public static Credential toDomainFromPersistence(CredentialPersistenceEntity entity) {
        Revocation revocation = entity.getRevokedAt() == null ? null : new Revocation(
                entity.getRevocationReason() == null ? RevocationReason.OTHER : RevocationReason.fromValue(entity.getRevocationReason()),
                entity.getRevocationNote(), entity.getRevokedAt(), operator(entity.getRevokedBy()));
        return Credential.reconstitute(entity.getId(), entity.getPropertyId(), new CardId(entity.getCardId()),
                CredentialType.fromValue(entity.getType()), entity.getHolderName(), entity.getStaffMemberId(),
                entity.getBookingId(), entity.getBookingCode(), entity.getRoomId(),
                entity.getScope() == null || entity.getScope().isBlank() ? null : StaffScope.fromValue(entity.getScope()),
                new ValidityPeriod(entity.getValidFrom(), entity.getValidUntil()), entity.getIssuedAt(),
                operator(entity.getIssuedBy()), revocation);
    }

    public static CredentialPersistenceEntity toPersistenceFromDomain(Credential credential) {
        var entity = new CredentialPersistenceEntity();
        if (credential.getId() != null) entity.setId(credential.getId());
        entity.setPropertyId(credential.getPropertyId());
        entity.setCardId(credential.getCardId().value());
        entity.setType(credential.getType().value());
        entity.setHolderName(credential.getHolderName());
        entity.setStaffMemberId(credential.getStaffMemberId());
        entity.setBookingId(credential.getBookingId());
        entity.setBookingCode(credential.getBookingCode());
        entity.setRoomId(credential.getRoomId());
        entity.setScope(credential.getScope() == null ? null : credential.getScope().value());
        entity.setValidFrom(credential.getValidFrom());
        entity.setValidUntil(credential.getValidUntil());
        entity.setIssuedAt(credential.getIssuedAt());
        entity.setIssuedBy(credential.getIssuedBy() == null ? null : credential.getIssuedBy().toString());
        var revocation = credential.getRevocation();
        if (revocation != null) {
            entity.setRevokedAt(revocation.at());
            entity.setRevokedBy(revocation.operatorId() == null ? null : revocation.operatorId().toString());
            entity.setRevocationReason(revocation.reason().value());
            entity.setRevocationNote(revocation.note());
        }
        return entity;
    }

    /** @return the operator id stored as text, or {@code null} for a name of the first releases */
    public static Long operator(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
