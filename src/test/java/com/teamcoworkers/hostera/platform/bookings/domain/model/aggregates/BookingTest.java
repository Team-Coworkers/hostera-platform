package com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.CancellationReason;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.DocumentType;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.GuestDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PaymentStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PreferredLanguage;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.StayDetails;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);
    private static final Instant NOW = Instant.parse("2026-12-01T15:00:00Z");

    private static Booking booking() {
        return new Booking(1L, "BKG-1001", new GuestDetails("Adriana Torres", "adriana@example.com", null, PreferredLanguage.ES),
                new StayDetails(TODAY, TODAY.plusDays(2), 2, 1L, 12L, 1L), null, new BigDecimal("370.00"), NOW, false);
    }

    @Test
    void aNewBookingIsPendingAndCanBeConfirmedOrCancelled() {
        var booking = booking();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(booking.allowedTransitions(TODAY)).containsExactly(BookingStatus.CONFIRMED, BookingStatus.CANCELLED);
    }

    @Test
    void eachChangeIncreasesTheVersion() {
        var booking = booking().confirm(NOW, 4L);
        assertThat(booking.getVersion()).isEqualTo(2);
        booking.checkIn(TODAY, DocumentType.DNI, "45871236", true, NOW, 4L);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CHECKED_IN);
        assertThat(booking.getVersion()).isEqualTo(3);
    }

    @Test
    void theOtherCancellationReasonNeedsANote() {
        assertThatThrownBy(() -> booking().cancel(CancellationReason.OTHER, " ", NOW, 4L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aBookingWithABalanceDueCannotBeCheckedOut() {
        var booking = booking().confirm(NOW, 4L).checkIn(TODAY, DocumentType.DNI, "45871236", true, NOW, 4L);
        assertThat(booking.paymentStatus(new BigDecimal("100"))).isEqualTo(PaymentStatus.PARTIALLY_PAID);
        assertThatThrownBy(() -> booking.checkOut(new BigDecimal("270"), null, null, NOW, 4L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theNextCodeFollowsTheLatestOfTheProperty() {
        assertThat(Booking.nextCode(1L, 0)).isEqualTo("BKG-1001");
        assertThat(Booking.nextCode(1L, 1061)).isEqualTo("BKG-1062");
        assertThat(Booking.numberOf("BKG-1048")).isEqualTo(1048);
    }
}
