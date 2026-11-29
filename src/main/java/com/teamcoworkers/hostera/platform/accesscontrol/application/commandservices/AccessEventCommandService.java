package com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.RecordAccessEventCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.AccessEventError;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

public interface AccessEventCommandService {
    Result<AccessEvent, AccessEventError> handle(RecordAccessEventCommand command);
}
