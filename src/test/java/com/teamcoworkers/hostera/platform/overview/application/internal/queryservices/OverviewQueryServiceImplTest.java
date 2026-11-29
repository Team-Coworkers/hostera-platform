package com.teamcoworkers.hostera.platform.overview.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.overview.application.errors.OverviewError;
import com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl.ExternalBookingService;
import com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl.ExternalPropertyService.PropertyFact;
import com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl.ExternalRoomService;
import com.teamcoworkers.hostera.platform.overview.application.queries.GetPropertyOverviewQuery;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.PaymentFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.RoomFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.StayFact;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OverviewQueryServiceImplTest {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);

    @Mock private ExternalBookingService externalBookingService;
    @Mock private ExternalRoomService externalRoomService;
    @Mock private ExternalPropertyService externalPropertyService;
    @Mock private PropertyClock propertyClock;

    @InjectMocks
    private OverviewQueryServiceImpl service;

    @Test
    void buildsTheOverviewOfThePeriodWithTheDaysOfLima() {
        when(propertyClock.today()).thenReturn(TODAY);
        when(propertyClock.atLocalTime(any(LocalDate.class), eq(LocalTime.MIDNIGHT)))
                .thenAnswer(call -> ((LocalDate) call.getArgument(0)).atTime(LocalTime.MIDNIGHT).atZone(LIMA).toOffsetDateTime());
        when(externalPropertyService.fetchProperty(1L)).thenReturn(Optional.of(new PropertyFact("Cartagena 04", "PEN")));
        when(externalRoomService.fetchRooms(1L, TODAY)).thenReturn(List.of(new RoomFact(1L, "201", "occupied"),
                new RoomFact(2L, "203", "available")));
        var stay = new StayFact(9L, "BKG-1009", "checked-in", "Ana Ruiz", 1L, TODAY, TODAY.plusDays(2));
        when(externalBookingService.fetchStays(1L, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))).thenReturn(List.of(stay));
        when(externalBookingService.fetchStays(1L, TODAY, TODAY)).thenReturn(List.of(stay));
        var from = LocalDate.of(2026, 11, 1).atStartOfDay(LIMA).toInstant();
        var to = LocalDate.of(2026, 12, 1).atStartOfDay(LIMA).toInstant();
        when(externalBookingService.fetchPayments(1L, from, to)).thenReturn(List.of(new PaymentFact(9L, 1L, new BigDecimal("390"))));

        var overview = service.handle(new GetPropertyOverviewQuery(1L, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .toOptional().orElseThrow();

        assertThat(overview.propertyName()).isEqualTo("Cartagena 04");
        assertThat(overview.today()).isEqualTo(TODAY);
        assertThat(overview.totalRevenue()).isEqualByComparingTo("390.00");
        assertThat(overview.occupancy().nights()).isEqualTo(30);
        assertThat(overview.occupancy().soldRoomNights()).isEqualTo(2);
        assertThat(overview.arrivalsToday()).hasSize(1);
        assertThat(overview.roomsByStatus().get(2).count()).isEqualTo(1);
    }

    @Test
    void rejectsAReversedPeriodBeforeReadingTheOtherContexts() {
        when(propertyClock.today()).thenReturn(TODAY);

        var result = service.handle(new GetPropertyOverviewQuery(1L, TODAY, TODAY.minusDays(1)));

        assertThat(result).isEqualTo(Result.failure(OverviewError.INVALID_PERIOD));
        verifyNoInteractions(externalBookingService, externalRoomService);
    }

    @Test
    void answersPropertyNotFoundForAnUnknownProperty() {
        when(propertyClock.today()).thenReturn(TODAY);
        when(externalPropertyService.fetchProperty(99L)).thenReturn(Optional.empty());

        assertThat(service.handle(new GetPropertyOverviewQuery(99L, null, null))).isEqualTo(Result.failure(OverviewError.PROPERTY_NOT_FOUND));
    }
}
