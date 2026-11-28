package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialStatus;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialType;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.DenialReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.Revocation;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.RevocationReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.StaffScope;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.time.Instant;
import java.util.Optional;

/**
 * Credential aggregate root: an RFID card that opens doors of a property.
 * <p>
 * A guest key card belongs to a checked-in booking, opens its room and ends at the check-out. A
 * staff credential belongs to a staff member and opens the areas of its scope. A credential is
 * never edited: a lost or damaged card is revoked, or replaced by a new card that keeps the rest.
 * </p>
 */
@Getter
public class Credential extends AbstractDomainAggregateRoot<Credential> {
    private Long id;
    private Long propertyId;
    private CardId cardId;
    private CredentialType type;
    private String holderName;
    private Long staffMemberId;
    private Long bookingId;
    private String bookingCode;
    private Long roomId;
    private StaffScope scope;
    private ValidityPeriod validityPeriod;
    private Instant issuedAt;
    private Long issuedBy;
    private Revocation revocation;

    private Credential() {
    }

    /** Issues a guest key card of a booking that opens its room until the end of the stay. */
    public static Credential guestKeyCard(Long propertyId, Long bookingId, String bookingCode, Long roomId, String holderName,
                                          ValidityPeriod validityPeriod, CardId cardId, Long issuedBy, Instant issuedAt) {
        requirePositive(propertyId, "Property id");
        requirePositive(bookingId, "Booking id");
        requirePositive(roomId, "Room id");
        requirePositive(issuedBy, "Operator id");
        if (bookingCode == null || bookingCode.isBlank()) throw new IllegalArgumentException("The booking code is required");
        if (validityPeriod == null || validityPeriod.validUntil() == null)
            throw new IllegalArgumentException("A guest key card must have an end of validity");
        var credential = new Credential();
        credential.propertyId = propertyId;
        credential.type = CredentialType.GUEST_KEY_CARD;
        credential.holderName = requireName(holderName);
        credential.bookingId = bookingId;
        credential.bookingCode = bookingCode.trim();
        credential.roomId = roomId;
        credential.cardId = requireCard(cardId);
        credential.validityPeriod = validityPeriod;
        credential.issuedAt = issuedAt;
        credential.issuedBy = issuedBy;
        return credential;
    }

    /** Issues the credential of a staff member. */
    public static Credential staffCredential(Long propertyId, Long staffMemberId, String holderName, StaffScope scope,
                                             ValidityPeriod validityPeriod, CardId cardId, Long issuedBy, Instant issuedAt) {
        requirePositive(propertyId, "Property id");
        requirePositive(staffMemberId, "Staff member id");
        requirePositive(issuedBy, "Operator id");
        if (scope == null) throw new IllegalArgumentException("A staff credential needs its scope");
        if (validityPeriod == null) throw new IllegalArgumentException("The validity is required");
        var credential = new Credential();
        credential.propertyId = propertyId;
        credential.type = CredentialType.STAFF_CREDENTIAL;
        credential.holderName = requireName(holderName);
        credential.staffMemberId = staffMemberId;
        credential.scope = scope;
        credential.cardId = requireCard(cardId);
        credential.validityPeriod = validityPeriod;
        credential.issuedAt = issuedAt;
        credential.issuedBy = issuedBy;
        return credential;
    }

    public static Credential reconstitute(Long id, Long propertyId, CardId cardId, CredentialType type, String holderName,
                                          Long staffMemberId, Long bookingId, String bookingCode, Long roomId,
                                          StaffScope scope, ValidityPeriod validityPeriod, Instant issuedAt, Long issuedBy,
                                          Revocation revocation) {
        var credential = new Credential();
        credential.id = id;
        credential.propertyId = propertyId;
        credential.cardId = cardId;
        credential.type = type;
        credential.holderName = holderName;
        credential.staffMemberId = staffMemberId;
        credential.bookingId = bookingId;
        credential.bookingCode = bookingCode;
        credential.roomId = roomId;
        credential.scope = scope;
        credential.validityPeriod = validityPeriod;
        credential.issuedAt = issuedAt;
        credential.issuedBy = issuedBy;
        credential.revocation = revocation;
        return credential;
    }

    public boolean isGuestKeyCard() {
        return type == CredentialType.GUEST_KEY_CARD;
    }

    public boolean isRevoked() {
        return revocation != null;
    }

    public Instant getValidFrom() {
        return validityPeriod.validFrom();
    }

    public Instant getValidUntil() {
        return validityPeriod.validUntil();
    }

    public CredentialStatus statusAt(Instant moment) {
        if (revocation != null) return CredentialStatus.REVOKED;
        if (moment.isBefore(validityPeriod.validFrom())) return CredentialStatus.SCHEDULED;
        if (validityPeriod.validUntil() != null && !moment.isBefore(validityPeriod.validUntil())) return CredentialStatus.EXPIRED;
        return CredentialStatus.ACTIVE;
    }

    /** @return whether the credential still opens doors at the moment or will later */
    public boolean isUsableAt(Instant moment) {
        var status = statusAt(moment);
        return status == CredentialStatus.ACTIVE || status == CredentialStatus.SCHEDULED;
    }

    /**
     * Revokes an active or scheduled credential.
     *
     * @throws IllegalStateException when the credential no longer opens doors
     */
    public Credential revoke(RevocationReason reason, String note, Long operatorId, Instant at) {
        requirePositive(operatorId, "Operator id");
        if (!isUsableAt(at)) throw new IllegalStateException("Only an active or scheduled credential can be revoked");
        this.revocation = new Revocation(reason, note, at, operatorId);
        return this;
    }

    /**
     * Revokes the credential as replaced and issues a new card with the same holder, access and end.
     *
     * @return the new credential
     */
    public Credential replaceWith(CardId newCardId, Long operatorId, Instant at) {
        revoke(RevocationReason.REPLACED, null, operatorId, at);
        var replacement = new Credential();
        replacement.propertyId = propertyId;
        replacement.cardId = requireCard(newCardId);
        replacement.type = type;
        replacement.holderName = holderName;
        replacement.bookingId = bookingId;
        replacement.bookingCode = bookingCode;
        replacement.roomId = roomId;
        replacement.staffMemberId = staffMemberId;
        replacement.scope = scope;
        var validFrom = validityPeriod.validFrom().isAfter(at) ? validityPeriod.validFrom() : at;
        replacement.validityPeriod = new ValidityPeriod(validFrom, validityPeriod.validUntil());
        replacement.issuedAt = at;
        replacement.issuedBy = operatorId;
        return replacement;
    }

    /** Ends a usable credential at the moment, as a check-out does with the key cards of the stay. */
    public boolean endAt(Instant moment) {
        if (!isUsableAt(moment)) return false;
        validityPeriod = validityPeriod.endingAt(moment);
        return true;
    }

    /** @return why the reader does not open for this credential, or empty when it opens */
    public Optional<DenialReason> denialReasonAt(AccessPoint accessPoint, Long roomId, Instant moment) {
        return switch (statusAt(moment)) {
            case REVOKED -> Optional.of(DenialReason.REVOKED);
            case SCHEDULED -> Optional.of(DenialReason.NOT_ACTIVE_YET);
            case EXPIRED -> Optional.of(DenialReason.EXPIRED);
            case ACTIVE -> opens(accessPoint, roomId) ? Optional.empty() : Optional.of(DenialReason.OUTSIDE_SCOPE);
        };
    }

    private boolean opens(AccessPoint accessPoint, Long targetRoomId) {
        if (accessPoint == AccessPoint.MAIN_ENTRANCE || accessPoint == AccessPoint.ELEVATOR) return true;
        if (isGuestKeyCard()) return accessPoint == AccessPoint.ROOM_DOOR && roomId != null && roomId.equals(targetRoomId);
        return switch (scope) {
            case ALL_AREAS -> true;
            case ALL_ROOMS -> accessPoint == AccessPoint.ROOM_DOOR;
            case SERVICE_AREAS -> accessPoint == AccessPoint.SERVICE_CORRIDOR || accessPoint == AccessPoint.STORAGE_ROOM;
        };
    }

    private static void requirePositive(Long value, String name) {
        if (value == null || value <= 0) throw new IllegalArgumentException(name + " must be a positive number");
    }

    private static String requireName(String holderName) {
        if (holderName == null || holderName.isBlank()) throw new IllegalArgumentException("The holder name is required");
        return holderName.trim();
    }

    private static CardId requireCard(CardId cardId) {
        if (cardId == null) throw new IllegalArgumentException("The card id is required");
        return cardId;
    }
}
