package com.teamcoworkers.hostera.platform.communications.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.communications.application.commands.RecordGuestMessageCommand;
import com.teamcoworkers.hostera.platform.communications.application.commandservices.GuestMessageCommandService;
import com.teamcoworkers.hostera.platform.communications.application.errors.CommunicationError;
import com.teamcoworkers.hostera.platform.communications.application.internal.outboundservices.acl.ExternalStayService;
import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageLanguage;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageTemplate;
import com.teamcoworkers.hostera.platform.communications.domain.repositories.GuestMessageRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;

/**
 * Records the messages to the guests. The message is written from its template in the language of
 * the request, or else in the preferred language of the booking, and is only recorded: the platform
 * does not send emails.
 */
@Service
public class GuestMessageCommandServiceImpl implements GuestMessageCommandService {
    private final GuestMessageRepository guestMessageRepository;
    private final ExternalStayService externalStayService;
    private final PropertyClock propertyClock;

    public GuestMessageCommandServiceImpl(GuestMessageRepository guestMessageRepository, ExternalStayService externalStayService,
                                          PropertyClock propertyClock) {
        this.guestMessageRepository = guestMessageRepository;
        this.externalStayService = externalStayService;
        this.propertyClock = propertyClock;
    }

    @Override
    public Result<GuestMessage, CommunicationError> handle(RecordGuestMessageCommand command) {
        if (command.bookingId() == null) return Result.failure(CommunicationError.INVALID_INPUT);
        if (command.recordedBy() != null && command.recordedBy() <= 0) return Result.failure(CommunicationError.INVALID_INPUT);
        MessageTemplate template;
        try {
            template = MessageTemplate.fromValue(command.template());
        } catch (IllegalArgumentException exception) {
            return Result.failure(CommunicationError.UNKNOWN_TEMPLATE);
        }
        var stay = externalStayService.fetchStay(command.bookingId());
        if (stay.isEmpty()) return Result.failure(CommunicationError.BOOKING_NOT_FOUND);
        MessageLanguage language;
        try {
            language = MessageLanguage.fromValue(command.language() == null || command.language().isBlank()
                    ? stay.get().preferredLanguage() : command.language());
        } catch (IllegalArgumentException exception) {
            return Result.failure(CommunicationError.UNSUPPORTED_LANGUAGE);
        }
        if (!template.appliesTo(stay.get(), propertyClock.today())) return Result.failure(CommunicationError.TEMPLATE_NOT_APPLICABLE);
        return Result.success(guestMessageRepository.save(GuestMessage.compose(stay.get(), template, language, propertyClock.now(),
                command.recordedBy())));
    }
}
