package com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects;

import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessageTemplateTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);

    private static GuestStay stay(String status, LocalDate checkIn) {
        return new GuestStay(23L, 1L, "BKG-1071", status, "Adriana Torres", "adriana.torres@example.com", "es", "Cartagena 04", "201",
                checkIn, checkIn.plusDays(2));
    }

    @Test
    void writesTheConfirmationInEnglishWithTheDataOfTheStay() {
        var message = MessageTemplate.BOOKING_CONFIRMATION.render(stay("confirmed", LocalDate.of(2026, 12, 4)), MessageLanguage.EN);

        assertThat(message.subject()).isEqualTo("Your booking BKG-1071 at Cartagena 04 is confirmed");
        assertThat(message.body()).contains("Hello Adriana Torres,", "Check-in: December 4, 2026", "(2 nights)", "Room: 201");
        assertThat(message.body()).doesNotContain("{");
    }

    @Test
    void writesTheReminderInSpanish() {
        var message = MessageTemplate.ARRIVAL_REMINDER.render(stay("confirmed", LocalDate.of(2026, 12, 4)), MessageLanguage.ES);

        assertThat(message.subject()).isEqualTo("Recordatorio: tu estadía en Cartagena 04 empieza el 4 de diciembre de 2026");
        assertThat(message.body()).contains("Hola, Adriana Torres:", "termina el 6 de diciembre de 2026", "Reserva: BKG-1071");
    }

    @Test
    void theConfirmationFitsAConfirmedBookingAndTheReminderAStayThatHasNotStarted() {
        assertThat(MessageTemplate.BOOKING_CONFIRMATION.appliesTo(stay("confirmed", TODAY), TODAY)).isTrue();
        assertThat(MessageTemplate.BOOKING_CONFIRMATION.appliesTo(stay("pending", TODAY), TODAY)).isFalse();
        assertThat(MessageTemplate.ARRIVAL_REMINDER.appliesTo(stay("pending", TODAY), TODAY)).isTrue();
        assertThat(MessageTemplate.ARRIVAL_REMINDER.appliesTo(stay("confirmed", TODAY.minusDays(1)), TODAY)).isFalse();
        assertThat(MessageTemplate.ARRIVAL_REMINDER.appliesTo(stay("cancelled", TODAY.plusDays(3)), TODAY)).isFalse();
    }

    @Test
    void aMessageIsRecordedForTheGuestWithoutBeingSent() {
        var message = GuestMessage.compose(stay("confirmed", TODAY), MessageTemplate.BOOKING_CONFIRMATION, MessageLanguage.ES,
                Instant.parse("2026-11-29T15:00:00Z"), 4L);

        assertThat(message.getRecipient()).isEqualTo("adriana.torres@example.com");
        assertThat(message.getChannel()).isEqualTo("email");
        assertThat(message.getStatus()).isEqualTo(GuestMessage.RECORDED);
        assertThat(message.getSubject()).isEqualTo("Tu reserva BKG-1071 en Cartagena 04 está confirmada");
    }

    @Test
    void rejectsUnknownTemplatesAndLanguages() {
        assertThatThrownBy(() -> MessageTemplate.fromValue("welcome")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MessageLanguage.fromValue("fr")).isInstanceOf(IllegalArgumentException.class);
        assertThat(MessageTemplate.fromValue("Arrival-Reminder")).isEqualTo(MessageTemplate.ARRIVAL_REMINDER);
    }
}
