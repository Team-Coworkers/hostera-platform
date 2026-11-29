package com.teamcoworkers.hostera.platform.accesscontrol;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialStatus;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.AccessEventRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.CredentialRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.acl.AccessControlContextFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Starts the application with the demonstration seed and checks the key cards of a stay. */
@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:access-control;MODE=PostgreSQL;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
class AccessControlIntegrationTest {
    @Autowired private CredentialRepository credentialRepository;
    @Autowired private AccessEventRepository accessEventRepository;
    @Autowired private AccessControlContextFacade accessControlContextFacade;

    @Test
    void loadsTheDemonstrationCredentialsAndAccessEvents() {
        assertThat(credentialRepository.count()).isEqualTo(20);
        assertThat(accessEventRepository.count()).isEqualTo(77);
    }

    @Test
    void theKeyCardsOfAStayEndAtTheCheckOutAndACardIsNotEncodedTwice() {
        var now = Instant.now();
        var issue = accessControlContextFacade.issueGuestKeyCards(1L, 3L, "BKG-1032", 6L, "Elena Ferrer", now.minusSeconds(60),
                now.plus(Duration.ofDays(1)), List.of("E1E1"), 4L);
        assertThat(issue.succeeded()).isTrue();
        assertThat(accessControlContextFacade.issueGuestKeyCards(1L, 3L, "BKG-1032", 6L, "Elena Ferrer", now, now.plus(Duration.ofDays(1)),
                List.of("e1e1"), 4L).errorCode()).isEqualTo("DuplicateCardId");

        assertThat(accessControlContextFacade.endGuestKeyCards(3L, now)).isGreaterThanOrEqualTo(1);
        assertThat(credentialRepository.findById(issue.credentialIds().getFirst()).orElseThrow().statusAt(now.plusSeconds(1)))
                .isEqualTo(CredentialStatus.EXPIRED);
    }
}
