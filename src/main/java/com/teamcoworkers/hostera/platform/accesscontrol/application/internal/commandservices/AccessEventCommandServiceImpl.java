package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.RecordAccessEventCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices.AccessEventCommandService;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.AccessEventError;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CredentialStatus;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.AccessEventRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.CredentialRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Records the cards presented at the readers. The card is matched with the credential that was
 * active at that moment, or else with its newest credential, which then explains the denial.
 */
@Service
public class AccessEventCommandServiceImpl implements AccessEventCommandService {
    /** How far ahead of the platform the clock of a reader may run. */
    private static final Duration READER_CLOCK_TOLERANCE = Duration.ofMinutes(5);

    private final AccessEventRepository accessEventRepository;
    private final CredentialRepository credentialRepository;
    private final PropertyClock propertyClock;

    public AccessEventCommandServiceImpl(AccessEventRepository accessEventRepository, CredentialRepository credentialRepository,
                                         PropertyClock propertyClock) {
        this.accessEventRepository = accessEventRepository;
        this.credentialRepository = credentialRepository;
        this.propertyClock = propertyClock;
    }

    @Override
    public Result<AccessEvent, AccessEventError> handle(RecordAccessEventCommand command) {
        var occurredAt = command.occurredAt() == null ? propertyClock.now() : command.occurredAt();
        if (occurredAt.isAfter(propertyClock.now().plus(READER_CLOCK_TOLERANCE))) return Result.failure(AccessEventError.INVALID_INPUT);
        if (command.cardId() == null) return Result.failure(AccessEventError.INVALID_INPUT);
        var credential = presentedAt(credentialRepository.findAllByPropertyIdAndCardId(command.propertyId(), command.cardId()), occurredAt);
        if (credential.isEmpty()) return Result.failure(AccessEventError.CREDENTIAL_NOT_FOUND);
        try {
            return Result.success(accessEventRepository.save(AccessEvent.record(credential.get(), command.accessPoint(),
                    command.roomId(), occurredAt)));
        } catch (IllegalArgumentException exception) {
            return Result.failure(AccessEventError.INVALID_INPUT);
        }
    }

    private static Optional<Credential> presentedAt(List<Credential> credentials, Instant moment) {
        var newestFirst = credentials.stream().sorted(Comparator.comparing(Credential::getIssuedAt).reversed()).toList();
        return newestFirst.stream().filter(credential -> credential.statusAt(moment) == CredentialStatus.ACTIVE)
                .findFirst().or(() -> newestFirst.stream().findFirst());
    }
}
