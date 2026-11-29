package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueStaffCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.CredentialError;
import com.teamcoworkers.hostera.platform.accesscontrol.application.internal.outboundservices.acl.ExternalStaffService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.StaffScope;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CredentialCommandServiceImplTest {
    private static final Instant NOW = Instant.parse("2026-12-01T15:00:00Z");

    @Mock private CredentialRepository credentialRepository;
    @Mock private ExternalStaffService externalStaffService;
    @Mock private PropertyClock propertyClock;

    private CredentialCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CredentialCommandServiceImpl(credentialRepository, externalStaffService, propertyClock);
        lenient().when(propertyClock.now()).thenReturn(NOW);
        lenient().when(credentialRepository.save(any(Credential.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static IssueGuestKeyCardsCommand keyCards(String... cardIds) {
        return new IssueGuestKeyCardsCommand(1L, 3L, "BKG-1032", 6L, "Elena Ferrer",
                new ValidityPeriod(NOW, NOW.plus(Duration.ofDays(2))), List.of(cardIds).stream().map(CardId::new).toList(), 4L);
    }

    @Test
    void issuesOneKeyCardPerCard() {
        var result = service.handle(keyCards("8F2A", "8F2B"));

        assertThat(((Result.Success<List<Credential>, CredentialError>) result).value()).hasSize(2);
        verify(credentialRepository, times(2)).save(any(Credential.class));
    }

    @Test
    void aCardOfAUsableCredentialCannotBeEncodedAgain() {
        var inUse = Credential.staffCredential(1L, 2L, "Andrés León", StaffScope.ALL_ROOMS, new ValidityPeriod(NOW.minusSeconds(60), null),
                new CardId("8F2B"), 1L, NOW.minusSeconds(60));
        when(credentialRepository.findAllByPropertyIdAndCardId(1L, new CardId("8F2A"))).thenReturn(List.of());
        when(credentialRepository.findAllByPropertyIdAndCardId(1L, new CardId("8F2B"))).thenReturn(List.of(inUse));

        assertThat(service.handle(keyCards("8F2A", "8F2B"))).isEqualTo(Result.failure(CredentialError.DUPLICATE_CARD_ID));
        verify(credentialRepository, never()).save(any());
    }

    @Test
    void aStaffMemberHoldsOneUsableCredentialAtMost() {
        var current = Credential.staffCredential(1L, 2L, "Andrés León", StaffScope.ALL_ROOMS, new ValidityPeriod(NOW.minusSeconds(60), null),
                new CardId("A1C3"), 1L, NOW.minusSeconds(60));
        when(externalStaffService.fetchStaffMemberName(2L, 1L)).thenReturn(Optional.of("Andrés León"));
        when(credentialRepository.findAllByStaffMemberId(2L)).thenReturn(List.of(current));

        var result = service.handle(new IssueStaffCredentialCommand(1L, 2L, StaffScope.ALL_AREAS, new ValidityPeriod(NOW, null),
                new CardId("A1C4"), 1L));

        assertThat(result).isEqualTo(Result.failure(CredentialError.STAFF_CREDENTIAL_EXISTS));
    }

    @Test
    void aStaffMemberOfAnotherPropertyIsNotFound() {
        when(externalStaffService.fetchStaffMemberName(7L, 1L)).thenReturn(Optional.empty());

        assertThat(service.handle(new IssueStaffCredentialCommand(1L, 7L, StaffScope.ALL_AREAS, new ValidityPeriod(NOW, null),
                new CardId("A1C4"), 1L))).isEqualTo(Result.failure(CredentialError.STAFF_MEMBER_NOT_FOUND));
    }
}
