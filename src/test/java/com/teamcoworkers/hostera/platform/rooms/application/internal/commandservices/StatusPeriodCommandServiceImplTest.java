package com.teamcoworkers.hostera.platform.rooms.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.SetRoomStatusCommand;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalBookingService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DateRange;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomAssignment;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatusPeriodCommandServiceImplTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    @Mock private StatusPeriodRepository statusPeriodRepository;
    @Mock private RoomRepository roomRepository;
    @Mock private ExternalBookingService externalBookingService;

    private StatusPeriodCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new StatusPeriodCommandServiceImpl(statusPeriodRepository, roomRepository, externalBookingService);
        lenient().when(roomRepository.findById(5L)).thenReturn(Optional.of(Room.reconstitute(5L, 1L, "305", 3L, 3)));
    }

    @Test
    void aDayHeldByABookingCannotTakeAnOperationalStatus() {
        when(externalBookingService.fetchRoomAssignments(1L, DAY, DAY.plusDays(2), 5L))
                .thenReturn(List.of(new RoomAssignment(5L, "HB-1001", DAY.plusDays(2), DAY.plusDays(4), false)));

        var result = service.handle(new SetRoomStatusCommand(5L, OperationalStatus.BLOCKED, DAY, DAY.plusDays(2), "Owner use"));

        assertThat(result).isEqualTo(Result.failure(RoomError.ROOM_HELD_BY_BOOKING));
        verify(statusPeriodRepository, never()).save(any());
    }

    @Test
    void aNewStatusSplitsThePeriodThatCrossesTheRange() {
        var renovation = StatusPeriod.reconstitute(7L, 1L, 5L, OperationalStatus.OUT_OF_SERVICE, new DateRange(DAY, DAY.plusDays(9)), "Renovation");
        when(externalBookingService.fetchRoomAssignments(1L, DAY.plusDays(3), DAY.plusDays(4), 5L)).thenReturn(List.of());
        when(statusPeriodRepository.findAllByRoomIdAndPeriod(5L, DAY.plusDays(3), DAY.plusDays(4))).thenReturn(List.of(renovation));

        var result = service.handle(new SetRoomStatusCommand(5L, OperationalStatus.BLOCKED, DAY.plusDays(3), DAY.plusDays(4), "Owner use"));

        assertThat(result.isSuccess()).isTrue();
        var saved = ArgumentCaptor.forClass(StatusPeriod.class);
        verify(statusPeriodRepository, times(3)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(StatusPeriod::getStatus, StatusPeriod::getStartDate, StatusPeriod::getEndDate)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(OperationalStatus.OUT_OF_SERVICE, DAY, DAY.plusDays(2)),
                        org.assertj.core.groups.Tuple.tuple(OperationalStatus.OUT_OF_SERVICE, DAY.plusDays(5), DAY.plusDays(9)),
                        org.assertj.core.groups.Tuple.tuple(OperationalStatus.BLOCKED, DAY.plusDays(3), DAY.plusDays(4)));
    }

    @Test
    void theAvailableStatusRemovesThePeriodsInsideTheRange() {
        var cleaning = StatusPeriod.reconstitute(8L, 1L, 5L, OperationalStatus.NEEDS_CLEANING, new DateRange(DAY, DAY), "Cleaning");
        when(statusPeriodRepository.findAllByRoomIdAndPeriod(5L, DAY, DAY)).thenReturn(List.of(cleaning));

        assertThat(service.handle(new SetRoomStatusCommand(5L, null, DAY, DAY, null)).isSuccess()).isTrue();

        verify(statusPeriodRepository).delete(cleaning);
        verify(statusPeriodRepository, never()).save(any());
    }

    @Test
    void aRangeLongerThanAYearIsRejected() {
        assertThat(service.handle(new SetRoomStatusCommand(5L, OperationalStatus.BLOCKED, DAY, DAY.plusDays(366), "Owner use")))
                .isEqualTo(Result.failure(RoomError.INVALID_DATE_RANGE));
    }
}
