package com.teamcoworkers.hostera.platform.rooms.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.SetRoomStatusCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commandservices.StatusPeriodCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalBookingService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DateRange;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Sets the operational status of a room over a range of days. The periods of the room on those
 * days are trimmed, split or removed, so each day keeps one status at most.
 */
@Service
public class StatusPeriodCommandServiceImpl implements StatusPeriodCommandService {
    /** Longest range of days that one change of status may cover. */
    public static final int MAX_DAYS_PER_RANGE = 366;

    private final StatusPeriodRepository statusPeriodRepository;
    private final RoomRepository roomRepository;
    private final ExternalBookingService externalBookingService;

    public StatusPeriodCommandServiceImpl(StatusPeriodRepository statusPeriodRepository, RoomRepository roomRepository,
                                          ExternalBookingService externalBookingService) {
        this.statusPeriodRepository = statusPeriodRepository;
        this.roomRepository = roomRepository;
        this.externalBookingService = externalBookingService;
    }

    @Override
    @Transactional
    public Result<List<StatusPeriod>, RoomError> handle(SetRoomStatusCommand command) {
        if (command.startDate() == null || command.endDate() == null) return Result.failure(RoomError.INVALID_DATE_RANGE);
        var days = ChronoUnit.DAYS.between(command.startDate(), command.endDate()) + 1;
        if (days < 1 || days > MAX_DAYS_PER_RANGE) return Result.failure(RoomError.INVALID_DATE_RANGE);
        var found = roomRepository.findById(command.roomId());
        if (found.isEmpty()) return Result.failure(RoomError.ROOM_NOT_FOUND);
        var room = found.get();
        StatusPeriod newStatusPeriod = null;
        if (command.status() != null) {
            try {
                newStatusPeriod = new StatusPeriod(room.getPropertyId(), room.getId(), command.status(),
                        new DateRange(command.startDate(), command.endDate()), command.reason());
            } catch (IllegalArgumentException exception) {
                return Result.failure(RoomError.INVALID_INPUT);
            }
            // A day held by a booking takes its status from the booking, never from a status period
            var heldByBooking = externalBookingService.fetchRoomAssignments(room.getPropertyId(), command.startDate(),
                            command.endDate(), room.getId()).stream()
                    .anyMatch(assignment -> assignment.overlaps(command.startDate(), command.endDate()));
            if (heldByBooking) return Result.failure(RoomError.ROOM_HELD_BY_BOOKING);
        }
        for (var statusPeriod : statusPeriodRepository.findAllByRoomIdAndPeriod(room.getId(), command.startDate(), command.endDate())) {
            if (statusPeriod.isWithin(command.startDate(), command.endDate())) {
                statusPeriodRepository.delete(statusPeriod);
                continue;
            }
            var remainder = statusPeriod.releaseDays(command.startDate(), command.endDate());
            statusPeriodRepository.save(statusPeriod);
            remainder.ifPresent(statusPeriodRepository::save);
        }
        if (newStatusPeriod != null) statusPeriodRepository.save(newStatusPeriod);
        return Result.success(statusPeriodRepository.findAllByRoomId(room.getId()));
    }
}
