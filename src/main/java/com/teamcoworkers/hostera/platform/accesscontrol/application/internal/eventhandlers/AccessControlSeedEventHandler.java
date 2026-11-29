package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.eventhandlers;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessResult;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialType;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.DenialReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.HolderType;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.Revocation;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.RevocationReason;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.StaffScope;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.AccessEventRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.CredentialRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.infrastructure.persistence.jpa.assemblers.CredentialPersistenceAssembler;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.SeedCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;

/**
 * Loads the demonstration credentials and access events on an empty database, from
 * {@code seed/credentials.json} and {@code seed/access-events.json}, in the order that keeps their
 * identifiers. They are history, so they are saved as they are instead of being issued or
 * evaluated again. It runs after the bookings seed.
 */
@Service
public class AccessControlSeedEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccessControlSeedEventHandler.class);

    private record CredentialRow(Long propertyId, String cardId, String type, String holderName, Long staffMemberId,
                                 Long bookingId, String bookingCode, Long roomId, String scope, Instant validFrom,
                                 Instant validUntil, Instant issuedAt, String issuedBy, Instant revokedAt, String revokedBy,
                                 String revocationReason, String revocationNote) {
    }

    private record CredentialsFile(List<CredentialRow> credentials) {
    }

    private record AccessEventRow(Long propertyId, Instant occurredAt, Long credentialId, String cardId,
                                  String holderName, String holderType, String accessPoint, Long roomId,
                                  String result, String denialReason) {
    }

    private record AccessEventsFile(@JsonProperty("access-events") List<AccessEventRow> accessEvents) {
    }

    private final CredentialRepository credentialRepository;
    private final AccessEventRepository accessEventRepository;
    private final SeedCalendar seedCalendar;
    private final boolean seedEnabled;
    private final JsonMapper jsonMapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    public AccessControlSeedEventHandler(CredentialRepository credentialRepository, AccessEventRepository accessEventRepository,
                                         SeedCalendar seedCalendar,
                                         @Value("${app.seed.enabled:true}") boolean seedEnabled) {
        this.credentialRepository = credentialRepository;
        this.accessEventRepository = accessEventRepository;
        this.seedCalendar = seedCalendar;
        this.seedEnabled = seedEnabled;
    }

    @Order(30)
    @EventListener
    public void on(ApplicationReadyEvent event) {
        if (!seedEnabled || credentialRepository.count() > 0) return;
        var credentials = read("seed/credentials.json", CredentialsFile.class).credentials();
        var accessEvents = read("seed/access-events.json", AccessEventsFile.class).accessEvents();
        credentials.forEach(row -> credentialRepository.save(toCredential(row)));
        accessEvents.forEach(row -> accessEventRepository.save(AccessEvent.reconstitute(null, row.propertyId(), seedCalendar.shift(row.occurredAt()),
                row.credentialId(), row.cardId(), row.holderName(),
                row.holderType() == null ? null : HolderType.fromValue(row.holderType()),
                AccessPoint.fromValue(row.accessPoint()), row.roomId(), AccessResult.fromValue(row.result()),
                row.denialReason() == null ? null : DenialReason.fromValue(row.denialReason()))));
        LOGGER.info("Seeded {} credentials and {} access events", credentials.size(), accessEvents.size());
    }

    private Credential toCredential(CredentialRow row) {
        var revocation = row.revokedAt() == null ? null : new Revocation(
                row.revocationReason() == null ? RevocationReason.OTHER : RevocationReason.fromValue(row.revocationReason()),
                row.revocationNote(), seedCalendar.shift(row.revokedAt()), CredentialPersistenceAssembler.operator(row.revokedBy()));
        return Credential.reconstitute(null, row.propertyId(), new CardId(row.cardId()), CredentialType.fromValue(row.type()),
                row.holderName(), row.staffMemberId(), row.bookingId(), row.bookingCode(), row.roomId(),
                row.scope() == null || row.scope().isBlank() ? null : StaffScope.fromValue(row.scope()),
                new ValidityPeriod(seedCalendar.shift(row.validFrom()), seedCalendar.shift(row.validUntil())), seedCalendar.shift(row.issuedAt()),
                CredentialPersistenceAssembler.operator(row.issuedBy()), revocation);
    }

    private <T> T read(String path, Class<T> type) {
        try (InputStream input = new ClassPathResource(path).getInputStream()) {
            return jsonMapper.readValue(input, type);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the seed file " + path, e);
        }
    }
}
