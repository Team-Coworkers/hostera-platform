package com.teamcoworkers.hostera.platform.communications.infrastructure.persistence.jpa.assemblers;

import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageLanguage;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageTemplate;
import com.teamcoworkers.hostera.platform.communications.infrastructure.persistence.jpa.entities.GuestMessagePersistenceEntity;

/** Maps guest messages between the domain and the JPA persistence model. */
public final class GuestMessagePersistenceAssembler {
    private GuestMessagePersistenceAssembler() {
    }

    public static GuestMessage toDomainFromPersistence(GuestMessagePersistenceEntity entity) {
        return GuestMessage.reconstitute(entity.getId(), entity.getPropertyId(), entity.getBookingId(), entity.getBookingCode(),
                MessageTemplate.fromValue(entity.getTemplate()), MessageLanguage.fromValue(entity.getLanguage()), entity.getChannel(),
                entity.getRecipient(), entity.getSubject(), entity.getBody(), entity.getStatus(), entity.getRecordedAt(),
                entity.getRecordedBy());
    }

    public static GuestMessagePersistenceEntity toPersistenceFromDomain(GuestMessage message) {
        var entity = new GuestMessagePersistenceEntity();
        if (message.getId() != null) entity.setId(message.getId());
        entity.setPropertyId(message.getPropertyId());
        entity.setBookingId(message.getBookingId());
        entity.setBookingCode(message.getBookingCode());
        entity.setTemplate(message.getTemplate().value());
        entity.setLanguage(message.getLanguage().value());
        entity.setChannel(message.getChannel());
        entity.setRecipient(message.getRecipient());
        entity.setSubject(message.getSubject());
        entity.setBody(message.getBody());
        entity.setStatus(message.getStatus());
        entity.setRecordedAt(message.getRecordedAt());
        entity.setRecordedBy(message.getRecordedBy());
        return entity;
    }
}
