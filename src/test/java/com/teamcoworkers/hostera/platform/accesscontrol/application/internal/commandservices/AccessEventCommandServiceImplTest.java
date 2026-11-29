package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.RecordAccessEventCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.AccessEventError;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessResult;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialType;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.DenialReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.AccessEventRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.CredentialRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessEventCommandServiceImplTest {
    private static final Instant NOW = Instant.parse("2026-12-01T15:00:00Z");
    private static final CardId CARD = new CardId("8F2A");

    @Mock private AccessEventRepository accessEventRepository;
    @Mock private CredentialRepository credentialRepository;
    @Mock private PropertyClock propertyClock;

    private AccessEventCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AccessEventCommandServiceImpl(accessEventRepository, credentialRepository, propertyClock);
        when(propertyClock.now()).thenReturn(NOW);
        lenient().when(accessEventRepository.save(any(AccessEvent.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static Credential keyCard(Long id, Long roomId, Instant from, Instant until) {
        return Credential.reconstitute(id, 1L, CARD, CredentialType.GUEST_KEY_CARD, "Elena Ferrer", null, 3L, "BKG-1032",
                roomId, null, new ValidityPeriod(from, until), from, 4L, null);
    }

    @Test
    void theCardOpensWithTheCredentialActiveAtThatMoment() {
        var previousStay = keyCard(1L, 9L, NOW.minus(Duration.ofDays(5)), NOW.minus(Duration.ofDays(3)));
        var currentStay = keyCard(2L, 6L, NOW.minus(Duration.ofHours(2)), NOW.plus(Duration.ofDays(1)));
        when(credentialRepository.findAllByPropertyIdAndCardId(1L, CARD)).thenReturn(List.of(currentStay, previousStay));

        var result = service.handle(new RecordAccessEventCommand(1L, CARD, AccessPoint.ROOM_DOOR, 6L, null));

        var event = ((Result.Success<AccessEvent, AccessEventError>) result).value();
        assertThat(event.getCredentialId()).isEqualTo(2L);
        assertThat(event.getResult()).isEqualTo(AccessResult.GRANTED);
    }

    @Test
    void anExpiredCardIsDeniedWithItsReason() {
        when(credentialRepository.findAllByPropertyIdAndCardId(1L, CARD))
                .thenReturn(List.of(keyCard(1L, 6L, NOW.minus(Duration.ofDays(5)), NOW.minus(Duration.ofDays(3)))));

        var event = ((Result.Success<AccessEvent, AccessEventError>) service.handle(
                new RecordAccessEventCommand(1L, CARD, AccessPoint.ROOM_DOOR, 6L, NOW))).value();

        assertThat(event.getResult()).isEqualTo(AccessResult.DENIED);
        assertThat(event.getDenialReason()).isEqualTo(DenialReason.EXPIRED);
    }

    @Test
    void anUnknownCardIsRejected() {
        when(credentialRepository.findAllByPropertyIdAndCardId(1L, CARD)).thenReturn(List.of());

        assertThat(service.handle(new RecordAccessEventCommand(1L, CARD, AccessPoint.MAIN_ENTRANCE, null, NOW)))
                .isEqualTo(Result.failure(AccessEventError.CREDENTIAL_NOT_FOUND));
    }

    @Test
    void aReaderClockFarAheadIsRejected() {
        assertThat(service.handle(new RecordAccessEventCommand(1L, CARD, AccessPoint.MAIN_ENTRANCE, null, NOW.plus(Duration.ofMinutes(10)))))
                .isEqualTo(Result.failure(AccessEventError.INVALID_INPUT));
    }
}
