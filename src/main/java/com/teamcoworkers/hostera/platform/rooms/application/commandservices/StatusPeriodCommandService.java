package com.teamcoworkers.hostera.platform.rooms.application.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.SetRoomStatusCommand;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

import java.util.List;

public interface StatusPeriodCommandService {
    /** @return every status period of the room after the change */
    Result<List<StatusPeriod>, RoomError> handle(SetRoomStatusCommand command);
}
