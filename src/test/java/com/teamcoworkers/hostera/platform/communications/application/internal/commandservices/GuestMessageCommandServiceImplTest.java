package com.teamcoworkers.hostera.platform.communications.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.communications.application.commands.RecordGuestMessageCommand;
import com.teamcoworkers.hostera.platform.communications.application.errors.CommunicationError;
import com.teamcoworkers.hostera.platform.communications.application.internal.outboundservices.acl.ExternalStayService;
import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.GuestStay;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageLanguage;
import com.teamcoworkers.hostera.platform.communications.domain.repositories.GuestMessageRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GuestMessageCommandServiceImplTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);
    private static final Instant NOW = Instant.parse("2026-11-29T15:00:00Z");

    @Mock private GuestMessageRepository guestMessageRepository;
    @Mock private ExternalStayService externalStayService;
    @Mock private PropertyClock propertyClock;

    @InjectMocks
    private GuestMessageCommandServiceImpl service;

    private static GuestStay stay(String status) {
        return new GuestStay(23L, 1L, "BKG-1071", status, "Adriana Torres", "adriana.torres@example.com", "es", "Cartagena 04", "201",
                TODAY.plusDays(5), TODAY.plusDays(7));
    }

    @Test
    void recordsTheMessageInThePreferredLanguageOfTheBooking() {
        when(externalStayService.fetchStay(23L)).thenReturn(Optional.of(stay("confirmed")));
        when(propertyClock.today()).thenReturn(TODAY);
        when(propertyClock.now()).thenReturn(NOW);
        when(guestMessageRepository.save(any(GuestMessage.class))).thenAnswer(call -> call.getArgument(0));

        var message = service.handle(new RecordGuestMessageCommand(23L, "booking-confirmation", null, 4L)).toOptional().orElseThrow();

        assertThat(message.getLanguage()).isEqualTo(MessageLanguage.ES);
        assertThat(message.getBookingCode()).isEqualTo("BKG-1071");
        assertThat(message.getRecordedAt()).isEqualTo(NOW);
        assertThat(message.getRecordedBy()).isEqualTo(4L);
    }

    @Test
    void theRequestCanChooseTheLanguage() {
        when(externalStayService.fetchStay(23L)).thenReturn(Optional.of(stay("pending")));
        when(propertyClock.today()).thenReturn(TODAY);
        when(propertyClock.now()).thenReturn(NOW);
        when(guestMessageRepository.save(any(GuestMessage.class))).thenAnswer(call -> call.getArgument(0));

        var message = service.handle(new RecordGuestMessageCommand(23L, "arrival-reminder", "en", null)).toOptional().orElseThrow();

        assertThat(message.getLanguage()).isEqualTo(MessageLanguage.EN);
        assertThat(message.getSubject()).startsWith("Reminder:");
    }

    @Test
    void refusesATemplateThatDoesNotFitTheBooking() {
        when(externalStayService.fetchStay(23L)).thenReturn(Optional.of(stay("pending")));
        when(propertyClock.today()).thenReturn(TODAY);

        var result = service.handle(new RecordGuestMessageCommand(23L, "booking-confirmation", "es", null));

        assertThat(result).isEqualTo(Result.failure(CommunicationError.TEMPLATE_NOT_APPLICABLE));
        verify(guestMessageRepository, never()).save(any());
    }

    @Test
    void answersTheErrorOfEachInvalidRequest() {
        assertThat(service.handle(new RecordGuestMessageCommand(23L, "welcome", null, null)))
                .isEqualTo(Result.failure(CommunicationError.UNKNOWN_TEMPLATE));
        verifyNoInteractions(externalStayService);

        when(externalStayService.fetchStay(99L)).thenReturn(Optional.empty());
        assertThat(service.handle(new RecordGuestMessageCommand(99L, "arrival-reminder", null, null)))
                .isEqualTo(Result.failure(CommunicationError.BOOKING_NOT_FOUND));

        when(externalStayService.fetchStay(23L)).thenReturn(Optional.of(stay("confirmed")));
        assertThat(service.handle(new RecordGuestMessageCommand(23L, "arrival-reminder", "fr", null)))
                .isEqualTo(Result.failure(CommunicationError.UNSUPPORTED_LANGUAGE));
    }
}
