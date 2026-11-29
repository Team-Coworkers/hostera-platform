package com.teamcoworkers.hostera.platform.accesscontrol;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialStatus;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.AccessEventRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.CredentialRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.acl.AccessControlContextFacade;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Starts the application with the demonstration seed and checks the integration with the bookings context. */
@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:access-control;MODE=PostgreSQL;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
class AccessControlIntegrationTest {
    @Autowired private CredentialRepository credentialRepository;
    @Autowired private AccessEventRepository accessEventRepository;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private StatusPeriodRepository statusPeriodRepository;
    @Autowired private AccessControlContextFacade accessControlContextFacade;
    @Autowired private PropertyClock propertyClock;

    private void changeStatus(Booking booking, BookingStatus status) {
        booking.updateInformation(booking.getPropertyId(), booking.getCode(), status, booking.getGuest(),
                booking.getStay(), booking.getGuests(), booking.getRoomTypeId(), booking.getRoomId(),
                booking.getRatePlanId(), booking.getTotalAmount(), booking.getGuestRequest(), booking.getLifecycle());
        bookingRepository.save(booking);
    }

    @Test
    void loadsTheDemonstrationCredentialsAndAccessEvents() {
        assertThat(credentialRepository.count()).isEqualTo(20);
        assertThat(accessEventRepository.count()).isEqualTo(77);
        assertThat(credentialRepository.findById(1L)).hasValueSatisfying(credential ->
                assertThat(credential.getCardId().value()).isEqualTo("8F2A"));
    }

    @Test
    void checkingOutABookingEndsItsKeyCardsAndLeavesTheRoomForHousekeeping() {
        var now = propertyClock.now();
        var issue = accessControlContextFacade.issueGuestKeyCards(1L, 3L, "BKG-1032", 6L, "Elena Ferrer", now.minusSeconds(60),
                now.plus(Duration.ofDays(1)), List.of("E1E1", "E1E2"), 4L);
        assertThat(issue.succeeded()).isTrue();
        var booking = bookingRepository.findById(3L).orElseThrow();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CHECKED_IN);

        changeStatus(booking, BookingStatus.CHECKED_OUT);

        var today = propertyClock.today();
        assertThat(statusPeriodRepository.findAllByRoomIdAndPeriod(6L, today, today)).extracting(StatusPeriod::getStatus)
                .containsExactly(OperationalStatus.NEEDS_CLEANING);
        assertThat(issue.credentialIds()).allSatisfy(id -> assertThat(credentialRepository.findById(id).orElseThrow()
                .statusAt(propertyClock.now().plusSeconds(1))).isEqualTo(CredentialStatus.EXPIRED));
    }

    @Test
    void aCardOfAUsableCredentialIsRejected() {
        var now = propertyClock.now();
        accessControlContextFacade.issueGuestKeyCards(1L, 8L, "BKG-1040", 9L, "Guest", now, now.plus(Duration.ofDays(1)), List.of("D0D0"), 4L);

        var again = accessControlContextFacade.issueGuestKeyCards(1L, 8L, "BKG-1040", 9L, "Guest", now, now.plus(Duration.ofDays(1)),
                List.of("d0d0"), 4L);

        assertThat(again.errorCode()).isEqualTo("DuplicateCardId");
    }
}
