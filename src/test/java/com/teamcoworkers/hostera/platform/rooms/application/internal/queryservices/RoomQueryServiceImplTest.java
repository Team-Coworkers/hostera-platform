package com.teamcoworkers.hostera.platform.rooms.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalBookingService;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomAvailabilityByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DateRange;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DayStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomAssignment;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomDayStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomQueryServiceImplTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    @Mock private RoomRepository roomRepository;
    @Mock private StatusPeriodRepository statusPeriodRepository;
    @Mock private ExternalBookingService externalBookingService;

    private RoomQueryServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new RoomQueryServiceImpl(roomRepository, statusPeriodRepository, externalBookingService);
        when(roomRepository.findAllByPropertyId(1L)).thenReturn(List.of(Room.reconstitute(1L, 1L, "201", 1L, 2),
                Room.reconstitute(2L, 1L, "203", 2L, 2)));
        when(statusPeriodRepository.findAllByPropertyIdAndPeriod(1L, DAY, DAY.plusDays(6))).thenReturn(List.of(
                StatusPeriod.reconstitute(1L, 1L, 2L, OperationalStatus.BLOCKED, new DateRange(DAY.plusDays(1), DAY.plusDays(2)), "Owner use")));
        when(externalBookingService.fetchRoomAssignments(1L, DAY, DAY.plusDays(6), null)).thenReturn(List.of(
                new RoomAssignment(1L, "HB-1001", DAY, DAY.plusDays(2), true),
                new RoomAssignment(1L, "HB-1002", DAY.plusDays(4), DAY.plusDays(6), false)));
    }

    @Test
    void eachDayTakesItsStatusFromTheBookingOrTheStatusPeriod() {
        var availability = service.handle(new GetRoomAvailabilityByPropertyIdQuery(1L, DAY, null));

        assertThat(availability).hasSize(2);
        assertThat(availability.get(0).days()).extracting(RoomDayStatus::status).containsExactly(
                DayStatus.OCCUPIED, DayStatus.OCCUPIED, DayStatus.AVAILABLE, DayStatus.AVAILABLE,
                DayStatus.BOOKED, DayStatus.BOOKED, DayStatus.AVAILABLE);
        assertThat(availability.get(1).days()).extracting(RoomDayStatus::status).containsExactly(
                DayStatus.AVAILABLE, DayStatus.BLOCKED, DayStatus.BLOCKED, DayStatus.AVAILABLE,
                DayStatus.AVAILABLE, DayStatus.AVAILABLE, DayStatus.AVAILABLE);
    }

    @Test
    void theStatusFilterKeepsTheRoomsWithThatStatusOnTheFirstDay() {
        var availability = service.handle(new GetRoomAvailabilityByPropertyIdQuery(1L, DAY, DayStatus.AVAILABLE));

        assertThat(availability).extracting(room -> room.room().getNumber()).containsExactly("203");
    }
}
