package com.teamcoworkers.hostera.platform.communications.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.communications.application.commands.RecordGuestMessageCommand;
import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import com.teamcoworkers.hostera.platform.communications.interfaces.rest.resources.GuestMessageResource;
import com.teamcoworkers.hostera.platform.communications.interfaces.rest.resources.RecordGuestMessageResource;

public final class GuestMessageResourceAssembler {
    private GuestMessageResourceAssembler() {
    }

    public static RecordGuestMessageCommand toCommand(Long bookingId, RecordGuestMessageResource resource) {
        return new RecordGuestMessageCommand(bookingId, resource.template(), resource.language(), resource.recordedBy());
    }

    public static GuestMessageResource toResource(GuestMessage message) {
        return new GuestMessageResource(message.getId(), message.getPropertyId(), message.getBookingId(), message.getBookingCode(),
                message.getTemplate().value(), message.getLanguage().value(), message.getChannel(), message.getRecipient(),
                message.getSubject(), message.getBody(), message.getStatus(), message.getRecordedAt(), message.getRecordedBy());
    }
}
