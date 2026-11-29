package com.teamcoworkers.hostera.platform.communications.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.GuestStay;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageLanguage;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageTemplate;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.time.Instant;

/**
 * Guest message aggregate root: a message to the guest of a booking, written from a template in
 * English or Spanish. The platform only records it, with the status {@value #RECORDED}; no email is
 * sent. A message is never edited afterwards.
 * <p>
 * Invariants: it belongs to a property and a booking; it has a template, a language, the email of
 * the guest, a subject, a body and the moment it was recorded.
 * </p>
 */
@Getter
public class GuestMessage extends AbstractDomainAggregateRoot<GuestMessage> {
    /** Channel of the messages to the guests. */
    public static final String EMAIL_CHANNEL = "email";
    /** Status of a message that the platform recorded without sending it. */
    public static final String RECORDED = "recorded";

    private Long id;
    private Long propertyId;
    private Long bookingId;
    private String bookingCode;
    private MessageTemplate template;
    private MessageLanguage language;
    private String channel;
    private String recipient;
    private String subject;
    private String body;
    private String status;
    private Instant recordedAt;
    private Long recordedBy;

    private GuestMessage() {
    }

    /** Writes the template for the stay in the language and records the message. */
    public static GuestMessage compose(GuestStay stay, MessageTemplate template, MessageLanguage language, Instant recordedAt,
                                       Long recordedBy) {
        if (stay == null) throw new IllegalArgumentException("The stay is required");
        if (template == null) throw new IllegalArgumentException("The template is required");
        if (language == null) throw new IllegalArgumentException("The language is required");
        var rendered = template.render(stay, language);
        return reconstitute(null, stay.propertyId(), stay.bookingId(), stay.bookingCode(), template, language, EMAIL_CHANNEL,
                stay.guestEmail(), rendered.subject(), rendered.body(), RECORDED, recordedAt, recordedBy);
    }

    public static GuestMessage reconstitute(Long id, Long propertyId, Long bookingId, String bookingCode, MessageTemplate template,
                                            MessageLanguage language, String channel, String recipient, String subject, String body,
                                            String status, Instant recordedAt, Long recordedBy) {
        if (propertyId == null || propertyId <= 0) throw new IllegalArgumentException("Property id must be a positive number");
        if (bookingId == null || bookingId <= 0) throw new IllegalArgumentException("Booking id must be a positive number");
        if (template == null || language == null) throw new IllegalArgumentException("The template and the language are required");
        if (recipient == null || recipient.isBlank()) throw new IllegalArgumentException("The recipient is required");
        if (subject == null || subject.isBlank() || body == null || body.isBlank())
            throw new IllegalArgumentException("The subject and the body are required");
        if (recordedAt == null) throw new IllegalArgumentException("The moment of the message is required");
        if (recordedBy != null && recordedBy <= 0) throw new IllegalArgumentException("Recorded by must be a positive number");
        var message = new GuestMessage();
        message.id = id;
        message.propertyId = propertyId;
        message.bookingId = bookingId;
        message.bookingCode = bookingCode;
        message.template = template;
        message.language = language;
        message.channel = channel == null || channel.isBlank() ? EMAIL_CHANNEL : channel;
        message.recipient = recipient.trim();
        message.subject = subject;
        message.body = body;
        message.status = status == null || status.isBlank() ? RECORDED : status;
        message.recordedAt = recordedAt;
        message.recordedBy = recordedBy;
        return message;
    }
}
