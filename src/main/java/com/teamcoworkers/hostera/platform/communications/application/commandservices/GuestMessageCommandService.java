package com.teamcoworkers.hostera.platform.communications.application.commandservices;

import com.teamcoworkers.hostera.platform.communications.application.commands.RecordGuestMessageCommand;
import com.teamcoworkers.hostera.platform.communications.application.errors.CommunicationError;
import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

public interface GuestMessageCommandService {
    Result<GuestMessage, CommunicationError> handle(RecordGuestMessageCommand command);
}
