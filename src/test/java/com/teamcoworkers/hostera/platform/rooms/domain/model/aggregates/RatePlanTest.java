package com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RatePlanTest {
    @Test
    void aRefundablePlanNeedsACancellationPolicy() {
        assertThatThrownBy(() -> new RatePlan(1L, "Flexible", true, " ", List.of(IncludedServices.ROOM_ONLY), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aPlanIncludesAtLeastOneService() {
        assertThatThrownBy(() -> new RatePlan(1L, "Flexible", false, null, List.of(), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void anEmptyListOfRoomTypesSellsEveryRoomType() {
        var everyType = new RatePlan(1L, "Flexible", false, null, List.of(IncludedServices.ROOM_ONLY), List.of());
        var suitesOnly = new RatePlan(1L, "Honeymoon", true, "Free cancellation until 7 days before arrival",
                List.of(IncludedServices.HALF_BOARD, IncludedServices.HALF_BOARD), List.of(4L));

        assertThat(everyType.appliesTo(9L)).isTrue();
        assertThat(suitesOnly.appliesTo(4L)).isTrue();
        assertThat(suitesOnly.appliesTo(1L)).isFalse();
        assertThat(suitesOnly.getIncludedServices()).containsExactly(IncludedServices.HALF_BOARD);
        assertThat(everyType.getCancellationPolicy()).isNull();
    }
}
