package com.teamcoworkers.hostera.platform.rooms.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.CreateRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.DeleteRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.UpdateRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RoomTypeCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RoomType;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.NightlyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.DailyRateRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomTypeRepository;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creates, changes and deletes room types. */
@Service
public class RoomTypeCommandServiceImpl implements RoomTypeCommandService {
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final RatePlanRepository ratePlanRepository;
    private final DailyRateRepository dailyRateRepository;
    private final ExternalPropertyService externalPropertyService;

    public RoomTypeCommandServiceImpl(RoomTypeRepository roomTypeRepository, RoomRepository roomRepository,
                                      RatePlanRepository ratePlanRepository, DailyRateRepository dailyRateRepository,
                                      ExternalPropertyService externalPropertyService) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.ratePlanRepository = ratePlanRepository;
        this.dailyRateRepository = dailyRateRepository;
        this.externalPropertyService = externalPropertyService;
    }

    @Override
    public Result<RoomType, RoomError> handle(CreateRoomTypeCommand command) {
        RoomType roomType;
        try {
            roomType = new RoomType(command.propertyId(), command.name(), command.capacity(), command.bedConfiguration(),
                    new NightlyRate(command.baseNightlyRate()));
        } catch (IllegalArgumentException exception) {
            return Result.failure(RoomError.INVALID_INPUT);
        }
        if (!externalPropertyService.existsProperty(roomType.getPropertyId())) return Result.failure(RoomError.PROPERTY_NOT_FOUND);
        if (roomTypeRepository.existsByPropertyIdAndNameAndIdIsNot(roomType.getPropertyId(), roomType.getName(), null))
            return Result.failure(RoomError.DUPLICATE_ROOM_TYPE_NAME);
        return Result.success(roomTypeRepository.save(roomType));
    }

    @Override
    public Result<RoomType, RoomError> handle(UpdateRoomTypeCommand command) {
        var found = roomTypeRepository.findById(command.roomTypeId());
        if (found.isEmpty()) return Result.failure(RoomError.ROOM_TYPE_NOT_FOUND);
        var roomType = found.get();
        var name = command.name() == null ? "" : command.name().trim();
        if (roomTypeRepository.existsByPropertyIdAndNameAndIdIsNot(roomType.getPropertyId(), name, roomType.getId()))
            return Result.failure(RoomError.DUPLICATE_ROOM_TYPE_NAME);
        try {
            roomType.updateInformation(command.name(), command.capacity(), command.bedConfiguration(),
                    new NightlyRate(command.baseNightlyRate()), command.status());
        } catch (IllegalArgumentException exception) {
            return Result.failure(RoomError.INVALID_INPUT);
        }
        return Result.success(roomTypeRepository.save(roomType));
    }

    @Override
    @Transactional
    public Result<RoomType, RoomError> handle(DeleteRoomTypeCommand command) {
        var found = roomTypeRepository.findById(command.roomTypeId());
        if (found.isEmpty()) return Result.failure(RoomError.ROOM_TYPE_NOT_FOUND);
        var roomType = found.get();
        if (roomRepository.existsByRoomTypeId(roomType.getId()) || ratePlanRepository.existsByRoomTypeId(roomType.getId()))
            return Result.failure(RoomError.ROOM_TYPE_IN_USE);
        // Plans that sell every room type may still price this one, and those prices go with it
        dailyRateRepository.findAllByRoomTypeId(roomType.getId()).forEach(dailyRateRepository::delete);
        roomTypeRepository.deleteById(roomType.getId());
        return Result.success(roomType);
    }
}
