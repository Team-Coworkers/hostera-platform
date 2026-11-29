package com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Templates of the messages to the guest of a booking, in English and Spanish.
 * <ul>
 *     <li>{@code booking-confirmation}: tells the guest that the booking is confirmed; it applies to a
 *     confirmed booking.</li>
 *     <li>{@code arrival-reminder}: reminds the guest of the arrival; it applies to a pending or
 *     confirmed booking whose check-in date is today or later.</li>
 * </ul>
 */
public enum MessageTemplate {
    BOOKING_CONFIRMATION("booking-confirmation",
            Map.of(MessageLanguage.EN, new Text("Your booking {code} at {property} is confirmed",
                            """
                            Hello {guest},

                            Your booking {code} at {property} is confirmed.
                            Check-in: {checkIn}
                            Check-out: {checkOut} ({nights} nights)
                            Room: {room}

                            We look forward to welcoming you."""),
                    MessageLanguage.ES, new Text("Tu reserva {code} en {property} está confirmada",
                            """
                            Hola, {guest}:

                            Tu reserva {code} en {property} está confirmada.
                            Llegada: {checkIn}
                            Salida: {checkOut} ({nights} noches)
                            Habitación: {room}

                            Te esperamos."""))),
    ARRIVAL_REMINDER("arrival-reminder",
            Map.of(MessageLanguage.EN, new Text("Reminder: your stay at {property} starts on {checkIn}",
                            """
                            Hello {guest},

                            This is a reminder that your stay at {property} starts on {checkIn} and ends on {checkOut}.
                            Booking: {code}
                            Room: {room}

                            Please show your identity document at the front desk when you check in. See you soon."""),
                    MessageLanguage.ES, new Text("Recordatorio: tu estadía en {property} empieza el {checkIn}",
                            """
                            Hola, {guest}:

                            Te recordamos que tu estadía en {property} empieza el {checkIn} y termina el {checkOut}.
                            Reserva: {code}
                            Habitación: {room}

                            Presenta tu documento de identidad en recepción al hacer el check-in. ¡Nos vemos pronto!""")));

    /** Subject and body of a template in one language, with placeholders such as {@code {guest}}. */
    public record Text(String subject, String body) {
    }

    /** Subject and body of a message after the placeholders were replaced with the data of the stay. */
    public record RenderedMessage(String subject, String body) {
    }

    private static final DateTimeFormatter ENGLISH_DATE = DateTimeFormatter.ofPattern("MMMM d, yyyy", MessageLanguage.EN.locale());
    private static final DateTimeFormatter SPANISH_DATE = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", MessageLanguage.ES.locale());

    private final String value;
    private final Map<MessageLanguage, Text> texts;

    MessageTemplate(String value, Map<MessageLanguage, Text> texts) {
        this.value = value;
        this.texts = texts;
    }

    /** @return the value exchanged with the clients */
    public String value() {
        return value;
    }

    /** @return whether the template fits the booking on the given day */
    public boolean appliesTo(GuestStay stay, LocalDate today) {
        return switch (this) {
            case BOOKING_CONFIRMATION -> "confirmed".equals(stay.status());
            case ARRIVAL_REMINDER -> ("pending".equals(stay.status()) || "confirmed".equals(stay.status()))
                    && !stay.checkInDate().isBefore(today);
        };
    }

    /** @return the subject and the body of the template in the language, with the data of the stay */
    public RenderedMessage render(GuestStay stay, MessageLanguage language) {
        var text = texts.get(language);
        var dates = language == MessageLanguage.ES ? SPANISH_DATE : ENGLISH_DATE;
        var values = Map.of(
                "{guest}", stay.guestName(),
                "{code}", stay.bookingCode(),
                "{property}", stay.propertyName().isEmpty() ? "Hostera" : stay.propertyName(),
                "{checkIn}", dates.format(stay.checkInDate()),
                "{checkOut}", dates.format(stay.checkOutDate()),
                "{nights}", String.valueOf(stay.nights()),
                "{room}", stay.roomNumber().isEmpty() ? "-" : stay.roomNumber());
        return new RenderedMessage(fill(text.subject(), values), fill(text.body(), values));
    }

    public static MessageTemplate fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim())) return candidate;
        throw new IllegalArgumentException("Message template must be one of: booking-confirmation, arrival-reminder");
    }

    private static String fill(String template, Map<String, String> values) {
        var result = template;
        for (var entry : values.entrySet()) result = result.replace(entry.getKey(), entry.getValue());
        return result;
    }
}
