package com.teamcoworkers.hostera.platform.overview.domain.services;

import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.PaymentFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.RoomFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.StayFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.ReportingPeriod;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PropertyOverviewCalculatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);

    private static final List<RoomFact> ROOMS = List.of(
            new RoomFact(1L, "201", "occupied"),
            new RoomFact(2L, "203", "available"),
            new RoomFact(3L, "210", "needs-cleaning"),
            new RoomFact(4L, "214", "available"));

    private static StayFact stay(Long id, String status, Long roomId, LocalDate checkIn, LocalDate checkOut) {
        return new StayFact(id, "BKG-%d".formatted(1000 + id), status, "Guest " + id, roomId, checkIn, checkOut);
    }

    @Test
    void addsUpThePaymentsOfEachRoomAndListsTheRoomsWithoutPayments() {
        var payments = List.of(new PaymentFact(10L, 1L, new BigDecimal("390")), new PaymentFact(10L, 1L, new BigDecimal("100.5")),
                new PaymentFact(11L, 3L, new BigDecimal("200")));

        var revenue = PropertyOverviewCalculator.revenueByRoom(ROOMS, payments);

        assertThat(revenue).hasSize(4);
        assertThat(revenue.getFirst().roomNumber()).isEqualTo("201");
        assertThat(revenue.getFirst().amount()).isEqualByComparingTo("490.50");
        assertThat(revenue.getFirst().payments()).isEqualTo(2);
        assertThat(revenue.get(1).amount()).isEqualByComparingTo("0");
        assertThat(revenue.get(2).amount()).isEqualByComparingTo("200");
    }

    @Test
    void countsTheNightsThatTheBookingsOccupyAndIgnoresCancelledOnesAndNoShows() {
        var period = new ReportingPeriod(LocalDate.of(2026, 11, 23), TODAY);
        var stays = List.of(
                stay(1L, "checked-out", 1L, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 25)),
                stay(2L, "checked-in", 2L, LocalDate.of(2026, 11, 28), LocalDate.of(2026, 12, 2)),
                stay(3L, "cancelled", 3L, LocalDate.of(2026, 11, 24), LocalDate.of(2026, 11, 26)),
                stay(4L, "no-show", 4L, LocalDate.of(2026, 11, 24), LocalDate.of(2026, 11, 26)));

        var occupancy = PropertyOverviewCalculator.occupancy(period, ROOMS.size(), stays);

        assertThat(occupancy.nights()).isEqualTo(7);
        assertThat(occupancy.availableRoomNights()).isEqualTo(28);
        assertThat(occupancy.soldRoomNights()).isEqualTo(4);
        assertThat(occupancy.rate()).isEqualByComparingTo("14.3");
        assertThat(occupancy.byDay()).hasSize(7);
        assertThat(occupancy.byDay().getFirst().occupiedRooms()).isEqualTo(1);
        assertThat(occupancy.byDay().getLast().rate()).isEqualByComparingTo("25.0");
    }

    @Test
    void theArrivalsOfTodayArePendingConfirmedOrAlreadyCheckedIn() {
        var stays = List.of(
                stay(5L, "confirmed", 2L, TODAY, TODAY.plusDays(2)),
                stay(6L, "checked-in", 1L, TODAY, TODAY.plusDays(1)),
                stay(7L, "cancelled", 4L, TODAY, TODAY.plusDays(1)),
                stay(8L, "confirmed", 3L, TODAY.plusDays(1), TODAY.plusDays(3)));

        var arrivals = PropertyOverviewCalculator.arrivals(TODAY, ROOMS, stays);

        assertThat(arrivals).extracting(arrival -> arrival.code()).containsExactly("BKG-1005", "BKG-1006");
        assertThat(arrivals.getFirst().roomNumber()).isEqualTo("203");
    }

    @Test
    void listsEveryStatusOfTodayEvenWithoutRooms() {
        var statuses = PropertyOverviewCalculator.roomsByStatus(ROOMS);

        assertThat(statuses).extracting(status -> status.status())
                .containsExactly("available", "booked", "occupied", "needs-cleaning", "blocked", "out-of-service");
        assertThat(statuses.getFirst().count()).isEqualTo(2);
        assertThat(statuses.getFirst().roomNumbers()).containsExactly("203", "214");
        assertThat(statuses.get(1).count()).isZero();
    }

    @Test
    void aPropertyWithoutRoomsHasZeroOccupancy() {
        var occupancy = PropertyOverviewCalculator.occupancy(new ReportingPeriod(TODAY, TODAY), 0, List.of());

        assertThat(occupancy.rate()).isEqualByComparingTo("0");
    }

    @Test
    void theDefaultPeriodIsTheLastSevenDaysAndAPeriodIsNeverReversedOrLongerThanAYear() {
        var period = ReportingPeriod.of(null, null, TODAY);

        assertThat(period.from()).isEqualTo(LocalDate.of(2026, 11, 23));
        assertThat(period.to()).isEqualTo(TODAY);
        assertThat(ReportingPeriod.of(TODAY, null, TODAY).to()).isEqualTo(TODAY.plusDays(6));
        assertThatThrownBy(() -> new ReportingPeriod(TODAY, TODAY.minusDays(1))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ReportingPeriod(TODAY, TODAY.plusDays(366))).isInstanceOf(IllegalArgumentException.class);
    }
}
