package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.acl;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.EndGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices.CredentialCommandService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/** What other bounded contexts may ask the access control context. */
@Service
public class AccessControlContextFacade {
    private static final String INVALID_CARD_ID = "InvalidCardId";

    private final CredentialCommandService credentialCommandService;

    public AccessControlContextFacade(CredentialCommandService credentialCommandService) {
        this.credentialCommandService = credentialCommandService;
    }

    /**
     * The result of encoding the key cards of a stay.
     *
     * @param errorCode the code of the error when no card was issued, such as {@code DuplicateCardId}
     */
    public record GuestKeyCardsIssue(List<Long> credentialIds, String errorCode) {
        public boolean succeeded() {
            return errorCode == null;
        }
    }

    /** Encodes the key cards of a checked-in booking; either every card is issued or none. */
    public GuestKeyCardsIssue issueGuestKeyCards(Long propertyId, Long bookingId, String bookingCode, Long roomId, String holderName,
                                                 Instant validFrom, Instant validUntil, List<String> cardIds, Long issuedBy) {
        IssueGuestKeyCardsCommand command;
        try {
            command = new IssueGuestKeyCardsCommand(propertyId, bookingId, bookingCode, roomId, holderName,
                    new ValidityPeriod(validFrom, validUntil), cardIds.stream().map(CardId::new).toList(), issuedBy);
        } catch (IllegalArgumentException | NullPointerException exception) {
            return new GuestKeyCardsIssue(List.of(), INVALID_CARD_ID);
        }
        return switch (credentialCommandService.handle(command)) {
            case Result.Success<?, ?>(var keyCards) -> new GuestKeyCardsIssue(((List<?>) keyCards).stream()
                    .map(keyCard -> ((com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential) keyCard).getId()).toList(), null);
            case Result.Failure<?, ?>(var error) -> new GuestKeyCardsIssue(List.of(),
                    ((com.teamcoworkers.hostera.platform.accesscontrol.application.errors.CredentialError) error).code());
        };
    }

    /** @return how many key cards of the booking were ended */
    public int endGuestKeyCards(Long bookingId, Instant endAt) {
        return credentialCommandService.handle(new EndGuestKeyCardsCommand(bookingId, endAt)) instanceof Result.Success<?, ?>(var ended)
                ? ((List<?>) ended).size() : 0;
    }
}
