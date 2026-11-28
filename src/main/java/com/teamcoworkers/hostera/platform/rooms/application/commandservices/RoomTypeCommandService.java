package com.teamcoworkers.hostera.platform.rooms.application.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.CreateRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.DeleteRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.UpdateRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RoomType;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

public interface RoomTypeCommandService {
    Result<RoomType, RoomError> handle(CreateRoomTypeCommand command);
    Result<RoomType, RoomError> handle(UpdateRoomTypeCommand command);
    Result<RoomType, RoomError> handle(DeleteRoomTypeCommand command);
}
