package com.teamcoworkers.hostera.platform.rooms.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.CreateRoomCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.UpdateRoomCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RoomCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomTypeRepository;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Creates and changes rooms. */
@Service
public class RoomCommandServiceImpl implements RoomCommandService {
    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final ExternalPropertyService externalPropertyService;

    public RoomCommandServiceImpl(RoomRepository roomRepository, RoomTypeRepository roomTypeRepository,
                                  ExternalPropertyService externalPropertyService) {
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.externalPropertyService = externalPropertyService;
    }

    @Override
    public Result<Room, RoomError> handle(CreateRoomCommand command) {
        Room room;
        try {
            room = new Room(command.propertyId(), command.number(), command.roomTypeId(), command.floor());
        } catch (IllegalArgumentException exception) {
            return Result.failure(RoomError.INVALID_INPUT);
        }
        if (!externalPropertyService.existsProperty(room.getPropertyId())) return Result.failure(RoomError.PROPERTY_NOT_FOUND);
        var roomTypeError = validateRoomType(room.getPropertyId(), room.getRoomTypeId(), null);
        if (roomTypeError.isPresent()) return Result.failure(roomTypeError.get());
        if (roomRepository.existsByPropertyIdAndNumberAndIdIsNot(room.getPropertyId(), room.getNumber(), null))
            return Result.failure(RoomError.DUPLICATE_ROOM_NUMBER);
        return Result.success(roomRepository.save(room));
    }

    @Override
    public Result<Room, RoomError> handle(UpdateRoomCommand command) {
        var found = roomRepository.findById(command.roomId());
        if (found.isEmpty()) return Result.failure(RoomError.ROOM_NOT_FOUND);
        var room = found.get();
        var roomTypeError = validateRoomType(room.getPropertyId(), command.roomTypeId(), room.getRoomTypeId());
        if (roomTypeError.isPresent()) return Result.failure(roomTypeError.get());
        var number = command.number() == null ? "" : command.number().trim();
        if (roomRepository.existsByPropertyIdAndNumberAndIdIsNot(room.getPropertyId(), number, room.getId()))
            return Result.failure(RoomError.DUPLICATE_ROOM_NUMBER);
        try {
            room.updateInformation(command.number(), command.roomTypeId(), command.floor());
        } catch (IllegalArgumentException exception) {
            return Result.failure(RoomError.INVALID_INPUT);
        }
        return Result.success(roomRepository.save(room));
    }

    /** A room takes an active type of its own property; it may keep a type that became inactive. */
    private Optional<RoomError> validateRoomType(Long propertyId, Long roomTypeId, Long currentRoomTypeId) {
        if (roomTypeId == null) return Optional.of(RoomError.INVALID_INPUT);
        var roomType = roomTypeRepository.findById(roomTypeId);
        if (roomType.isEmpty()) return Optional.of(RoomError.ROOM_TYPE_NOT_FOUND);
        if (!roomType.get().getPropertyId().equals(propertyId)) return Optional.of(RoomError.ROOM_TYPE_FROM_ANOTHER_PROPERTY);
        if (!roomType.get().isActive() && !roomTypeId.equals(currentRoomTypeId)) return Optional.of(RoomError.INACTIVE_ROOM_TYPE);
        return Optional.empty();
    }
}
