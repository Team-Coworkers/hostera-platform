package com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DateRange;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatusPeriodTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    private static StatusPeriod period(int from, int to) {
        return new StatusPeriod(1L, 5L, OperationalStatus.OUT_OF_SERVICE, new DateRange(DAY.plusDays(from), DAY.plusDays(to)), "Renovation");
    }

    @Test
    void releasingTheMiddleDaysSplitsThePeriod() {
        var period = period(0, 9);

        var remainder = period.releaseDays(DAY.plusDays(3), DAY.plusDays(5));

        assertThat(period.getStartDate()).isEqualTo(DAY);
        assertThat(period.getEndDate()).isEqualTo(DAY.plusDays(2));
        assertThat(remainder).hasValueSatisfying(after -> {
            assertThat(after.getStartDate()).isEqualTo(DAY.plusDays(6));
            assertThat(after.getEndDate()).isEqualTo(DAY.plusDays(9));
            assertThat(after.getReason()).isEqualTo("Renovation");
        });
    }

    @Test
    void releasingTheFirstDaysTrimsTheStart() {
        var period = period(0, 9);

        assertThat(period.releaseDays(DAY.minusDays(2), DAY.plusDays(1))).isEmpty();
        assertThat(period.getStartDate()).isEqualTo(DAY.plusDays(2));
        assertThat(period.getEndDate()).isEqualTo(DAY.plusDays(9));
    }

    @Test
    void aPeriodInsideTheRangeIsRemovedInsteadOfTrimmed() {
        var period = period(2, 4);

        assertThat(period.isWithin(DAY, DAY.plusDays(5))).isTrue();
        assertThatThrownBy(() -> period.releaseDays(DAY, DAY.plusDays(5))).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void onlyARoomThatNeedsCleaningCanStillBeBooked() {
        assertThat(period(0, 0).preventsBooking()).isTrue();
        assertThat(new StatusPeriod(1L, 5L, OperationalStatus.NEEDS_CLEANING, new DateRange(DAY, DAY), "Cleaning").preventsBooking()).isFalse();
    }
}
