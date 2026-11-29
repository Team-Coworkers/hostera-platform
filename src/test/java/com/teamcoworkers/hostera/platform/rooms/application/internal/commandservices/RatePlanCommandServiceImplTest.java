package com.teamcoworkers.hostera.platform.rooms.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.SetDailyRatesCommand;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RateError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RoomType;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.NightlyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.DailyRateRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatePlanCommandServiceImplTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 24);

    @Mock private RatePlanRepository ratePlanRepository;
    @Mock private DailyRateRepository dailyRateRepository;
    @Mock private RoomTypeRepository roomTypeRepository;
    @Mock private ExternalPropertyService externalPropertyService;

    private RatePlanCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new RatePlanCommandServiceImpl(ratePlanRepository, dailyRateRepository, roomTypeRepository, externalPropertyService);
        var honeymoon = RatePlan.reconstitute(4L, 1L, "Honeymoon", true, "Free cancellation until 7 days before arrival",
                List.of(IncludedServices.HALF_BOARD), List.of(4L), ActivationStatus.ACTIVE);
        when(ratePlanRepository.findById(4L)).thenReturn(Optional.of(honeymoon));
        when(roomTypeRepository.findAllByPropertyId(1L)).thenReturn(List.of(
                RoomType.reconstitute(1L, 1L, "Standard", 2, "1 queen", new NightlyRate(new BigDecimal("180")), ActivationStatus.ACTIVE),
                RoomType.reconstitute(4L, 1L, "Suite", 4, "1 king + sofa bed", new NightlyRate(new BigDecimal("420")), ActivationStatus.ACTIVE)));
    }

    @Test
    void setsOneDailyRatePerNightOfTheRange() {
        when(dailyRateRepository.findAllByRatePlanIdAndRoomTypeIdAndPeriod(4L, 4L, DAY, DAY.plusDays(2))).thenReturn(List.of());
        when(dailyRateRepository.save(any(DailyRate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.handle(new SetDailyRatesCommand(4L, 4L, DAY, DAY.plusDays(2), new BigDecimal("480.00")));

        assertThat(result.isSuccess()).isTrue();
        assertThat(((Result.Success<List<DailyRate>, RateError>) result).value()).hasSize(3)
                .allSatisfy(rate -> assertThat(rate.getAmount().amount()).isEqualByComparingTo("480"));
        verify(dailyRateRepository, times(3)).save(any(DailyRate.class));
    }

    @Test
    void withoutAnAmountTheDailyRatesAreRemoved() {
        var christmas = DailyRate.reconstitute(9L, 1L, 4L, 4L, DAY, new NightlyRate(new BigDecimal("480")));
        when(dailyRateRepository.findAllByRatePlanIdAndRoomTypeIdAndPeriod(4L, 4L, DAY, DAY.plusDays(1))).thenReturn(List.of(christmas));

        var result = service.handle(new SetDailyRatesCommand(4L, 4L, DAY, DAY.plusDays(1), null));

        assertThat(((Result.Success<List<DailyRate>, RateError>) result).value()).isEmpty();
        verify(dailyRateRepository).delete(christmas);
        verify(dailyRateRepository, never()).save(any());
    }

    @Test
    void aRoomTypeThatThePlanDoesNotSellIsRejected() {
        assertThat(service.handle(new SetDailyRatesCommand(4L, 1L, DAY, DAY, new BigDecimal("200"))))
                .isEqualTo(Result.failure(RateError.ROOM_TYPE_NOT_IN_RATE_PLAN));
    }
}
