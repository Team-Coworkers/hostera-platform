package com.teamcoworkers.hostera.platform.rooms.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.DeleteRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RoomType;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.NightlyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.DailyRateRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomTypeRepository;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomTypeCommandServiceImplTest {
    @Mock private RoomTypeRepository roomTypeRepository;
    @Mock private RoomRepository roomRepository;
    @Mock private RatePlanRepository ratePlanRepository;
    @Mock private DailyRateRepository dailyRateRepository;
    @Mock private ExternalPropertyService externalPropertyService;

    private RoomTypeCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new RoomTypeCommandServiceImpl(roomTypeRepository, roomRepository, ratePlanRepository, dailyRateRepository, externalPropertyService);
        when(roomTypeRepository.findById(5L)).thenReturn(Optional.of(
                RoomType.reconstitute(5L, 1L, "Family", 5, "2 double + 1 single", new NightlyRate(new BigDecimal("340")), ActivationStatus.INACTIVE)));
    }

    @Test
    void aRoomTypeWithRoomsCannotBeDeleted() {
        when(roomRepository.existsByRoomTypeId(5L)).thenReturn(true);

        assertThat(service.handle(new DeleteRoomTypeCommand(5L))).isEqualTo(Result.failure(RoomError.ROOM_TYPE_IN_USE));
        verify(roomTypeRepository, never()).deleteById(anyLong());
    }

    @Test
    void deletingARoomTypeRemovesItsDailyRates() {
        var rate = DailyRate.reconstitute(3L, 1L, 1L, 5L, LocalDate.of(2026, 12, 25), new NightlyRate(new BigDecimal("380")));
        when(dailyRateRepository.findAllByRoomTypeId(5L)).thenReturn(List.of(rate));

        assertThat(service.handle(new DeleteRoomTypeCommand(5L)).isSuccess()).isTrue();
        verify(dailyRateRepository).delete(rate);
        verify(roomTypeRepository).deleteById(5L);
    }
}
