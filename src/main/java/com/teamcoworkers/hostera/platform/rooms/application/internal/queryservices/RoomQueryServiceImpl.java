package com.teamcoworkers.hostera.platform.rooms.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalBookingService;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllRoomsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomAvailabilityByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomByIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RoomQueryService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DayStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomAssignment;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomAvailability;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomDayStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Reads rooms and builds their availability calendar. The status of a day comes first from the
 * booking that holds the room, then from the status period that covers the day, and otherwise is
 * {@code available}.
 */
@Service
public class RoomQueryServiceImpl implements RoomQueryService {
    private final RoomRepository roomRepository;
    private final StatusPeriodRepository statusPeriodRepository;
    private final ExternalBookingService externalBookingService;

    public RoomQueryServiceImpl(RoomRepository roomRepository, StatusPeriodRepository statusPeriodRepository,
                                ExternalBookingService externalBookingService) {
        this.roomRepository = roomRepository;
        this.statusPeriodRepository = statusPeriodRepository;
        this.externalBookingService = externalBookingService;
    }

    @Override
    public List<Room> handle(GetAllRoomsByPropertyIdQuery query) {
        return roomRepository.findAllByPropertyId(query.propertyId());
    }

    @Override
    public Optional<Room> handle(GetRoomByIdQuery query) {
        return roomRepository.findById(query.roomId());
    }

    @Override
    public List<RoomAvailability> handle(GetRoomAvailabilityByPropertyIdQuery query) {
        var lastDate = query.startDate().plusDays(GetRoomAvailabilityByPropertyIdQuery.DAYS - 1L);
        var rooms = roomRepository.findAllByPropertyId(query.propertyId());
        var statusPeriods = statusPeriodRepository.findAllByPropertyIdAndPeriod(query.propertyId(), query.startDate(), lastDate);
        var assignments = externalBookingService.fetchRoomAssignments(query.propertyId(), query.startDate(), lastDate, null);
        return rooms.stream()
                .map(room -> new RoomAvailability(room, IntStream.range(0, GetRoomAvailabilityByPropertyIdQuery.DAYS)
                        .mapToObj(offset -> query.startDate().plusDays(offset))
                        .map(date -> new RoomDayStatus(date, dayStatus(room.getId(), date, assignments, statusPeriods)))
                        .toList()))
                .filter(availability -> query.status() == null || availability.days().getFirst().status() == query.status())
                .toList();
    }

    private static DayStatus dayStatus(Long roomId, LocalDate date, List<RoomAssignment> assignments, List<StatusPeriod> statusPeriods) {
        return assignments.stream()
                .filter(assignment -> assignment.roomId().equals(roomId) && assignment.covers(date))
                .findFirst().map(RoomAssignment::dayStatus)
                .orElseGet(() -> statusPeriods.stream()
                        .filter(period -> period.getRoomId().equals(roomId) && period.covers(date))
                        .findFirst().map(period -> DayStatus.fromOperationalStatus(period.getStatus()))
                        .orElse(DayStatus.AVAILABLE));
    }
}
