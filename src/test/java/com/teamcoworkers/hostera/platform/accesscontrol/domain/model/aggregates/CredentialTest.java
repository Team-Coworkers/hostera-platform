package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialStatus;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.DenialReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.RevocationReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.StaffScope;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CredentialTest {
    private static final Instant NOW = Instant.parse("2026-12-01T15:00:00Z");

    private static Credential keyCard() {
        return Credential.guestKeyCard(1L, 3L, "BKG-1032", 6L, "Elena Ferrer",
                new ValidityPeriod(NOW, NOW.plus(Duration.ofDays(2))), new CardId("8f2a"), 4L, NOW);
    }

    @Test
    void aCardIdHasFourHexadecimalCharacters() {
        assertThat(new CardId(" 8f2a ").value()).isEqualTo("8F2A");
        assertThatThrownBy(() -> new CardId("8F2")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CardId("8G2A")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aGuestKeyCardOpensOnlyItsRoomBesidesTheCommonAreas() {
        var card = keyCard();
        var during = NOW.plus(Duration.ofHours(1));

        assertThat(card.denialReasonAt(AccessPoint.ROOM_DOOR, 6L, during)).isEmpty();
        assertThat(card.denialReasonAt(AccessPoint.ELEVATOR, null, during)).isEmpty();
        assertThat(card.denialReasonAt(AccessPoint.ROOM_DOOR, 7L, during)).contains(DenialReason.OUTSIDE_SCOPE);
        assertThat(card.denialReasonAt(AccessPoint.STORAGE_ROOM, null, during)).contains(DenialReason.OUTSIDE_SCOPE);
        assertThat(card.denialReasonAt(AccessPoint.ROOM_DOOR, 6L, NOW.minusSeconds(1))).contains(DenialReason.NOT_ACTIVE_YET);
    }

    @Test
    void aServiceCredentialDoesNotOpenTheRooms() {
        var credential = Credential.staffCredential(1L, 2L, "Andrés León", StaffScope.SERVICE_AREAS,
                new ValidityPeriod(NOW, null), new CardId("A1C3"), 1L, NOW);

        assertThat(credential.denialReasonAt(AccessPoint.SERVICE_CORRIDOR, null, NOW)).isEmpty();
        assertThat(credential.denialReasonAt(AccessPoint.ROOM_DOOR, 6L, NOW)).contains(DenialReason.OUTSIDE_SCOPE);
    }

    @Test
    void replacingACardRevokesItAndKeepsTheAccessOnTheNewCard() {
        var card = keyCard();
        var later = NOW.plus(Duration.ofHours(3));

        var replacement = card.replaceWith(new CardId("8F2C"), 4L, later);

        assertThat(card.statusAt(later)).isEqualTo(CredentialStatus.REVOKED);
        assertThat(card.getRevocation().reason()).isEqualTo(RevocationReason.REPLACED);
        assertThat(replacement.getRoomId()).isEqualTo(6L);
        assertThat(replacement.getValidFrom()).isEqualTo(later);
        assertThat(replacement.getValidUntil()).isEqualTo(card.getValidUntil());
        assertThat(replacement.statusAt(later)).isEqualTo(CredentialStatus.ACTIVE);
    }

    @Test
    void anExpiredCredentialCannotBeRevokedAndTheOtherReasonNeedsANote() {
        var card = keyCard();

        assertThatThrownBy(() -> card.revoke(RevocationReason.LOST_CARD, null, 4L, NOW.plus(Duration.ofDays(3))))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> card.revoke(RevocationReason.OTHER, " ", 4L, NOW)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void endingTheStayExpiresTheKeyCard() {
        var card = keyCard();
        var checkOut = NOW.plus(Duration.ofDays(1));

        assertThat(card.endAt(checkOut)).isTrue();
        assertThat(card.statusAt(checkOut)).isEqualTo(CredentialStatus.EXPIRED);
        assertThat(card.endAt(checkOut.plusSeconds(60))).isFalse();
    }
}
