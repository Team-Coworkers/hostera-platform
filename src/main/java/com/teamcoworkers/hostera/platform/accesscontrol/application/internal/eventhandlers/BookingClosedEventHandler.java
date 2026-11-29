package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.eventhandlers;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.EndGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices.CredentialCommandService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.events.BookingClosedEvent;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;

/** Ends the key cards of a stay when its booking is checked out or cancelled, so they stop opening its room. */
@Service
public class BookingClosedEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingClosedEventHandler.class);

    private final CredentialCommandService credentialCommandService;

    public BookingClosedEventHandler(CredentialCommandService credentialCommandService) {
        this.credentialCommandService = credentialCommandService;
    }

    @EventListener
    public void on(BookingClosedEvent event) {
        if (credentialCommandService.handle(new EndGuestKeyCardsCommand(event.bookingId(), event.closedAt()))
                instanceof Result.Success<?, ?>(var ended) && !((List<?>) ended).isEmpty())
            LOGGER.info("Ended {} key cards of booking {} ({})", ((List<?>) ended).size(), event.bookingId(), event.status());
    }
}
