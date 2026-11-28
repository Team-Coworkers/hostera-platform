package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.EndGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueStaffCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.ReplaceCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.RevokeCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices.CredentialCommandService;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.CredentialError;
import com.teamcoworkers.hostera.platform.accesscontrol.application.internal.outboundservices.acl.ExternalStaffService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.CredentialRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

/**
 * Encodes, revokes, replaces and ends credentials. A card can only belong to one usable credential
 * of a property at a time, and a staff member holds one usable credential at most.
 */
@Service
public class CredentialCommandServiceImpl implements CredentialCommandService {
    private final CredentialRepository credentialRepository;
    private final ExternalStaffService externalStaffService;
    private final PropertyClock propertyClock;

    public CredentialCommandServiceImpl(CredentialRepository credentialRepository, ExternalStaffService externalStaffService,
                                        PropertyClock propertyClock) {
        this.credentialRepository = credentialRepository;
        this.externalStaffService = externalStaffService;
        this.propertyClock = propertyClock;
    }

    @Override
    @Transactional
    public Result<List<Credential>, CredentialError> handle(IssueGuestKeyCardsCommand command) {
        if (command.cardIds() == null || command.cardIds().isEmpty()) return Result.failure(CredentialError.INVALID_INPUT);
        if (new HashSet<>(command.cardIds()).size() != command.cardIds().size()) return Result.failure(CredentialError.DUPLICATE_CARD_ID);
        for (var cardId : command.cardIds())
            if (isCardInUse(command.propertyId(), cardId)) return Result.failure(CredentialError.DUPLICATE_CARD_ID);
        List<Credential> keyCards;
        try {
            var now = propertyClock.now();
            keyCards = command.cardIds().stream().map(cardId -> Credential.guestKeyCard(command.propertyId(), command.bookingId(),
                    command.bookingCode(), command.roomId(), command.holderName(), command.validityPeriod(), cardId,
                    command.issuedBy(), now)).toList();
        } catch (IllegalArgumentException | NullPointerException exception) {
            return Result.failure(CredentialError.INVALID_INPUT);
        }
        return Result.success(keyCards.stream().map(credentialRepository::save).toList());
    }

    @Override
    public Result<Credential, CredentialError> handle(IssueStaffCredentialCommand command) {
        var staffMemberName = externalStaffService.fetchStaffMemberName(command.staffMemberId(), command.propertyId());
        if (staffMemberName.isEmpty()) return Result.failure(CredentialError.STAFF_MEMBER_NOT_FOUND);
        var now = propertyClock.now();
        if (credentialRepository.findAllByStaffMemberId(command.staffMemberId()).stream().anyMatch(credential -> credential.isUsableAt(now)))
            return Result.failure(CredentialError.STAFF_CREDENTIAL_EXISTS);
        if (command.cardId() == null) return Result.failure(CredentialError.INVALID_INPUT);
        if (isCardInUse(command.propertyId(), command.cardId())) return Result.failure(CredentialError.DUPLICATE_CARD_ID);
        try {
            return Result.success(credentialRepository.save(Credential.staffCredential(command.propertyId(), command.staffMemberId(),
                    staffMemberName.get(), command.scope(), command.validityPeriod(), command.cardId(), command.issuedBy(), now)));
        } catch (IllegalArgumentException exception) {
            return Result.failure(CredentialError.INVALID_INPUT);
        }
    }

    @Override
    public Result<Credential, CredentialError> handle(RevokeCredentialCommand command) {
        var found = credentialRepository.findById(command.credentialId());
        if (found.isEmpty()) return Result.failure(CredentialError.CREDENTIAL_NOT_FOUND);
        try {
            return Result.success(credentialRepository.save(found.get().revoke(command.reason(), command.note(),
                    command.operatorId(), propertyClock.now())));
        } catch (IllegalArgumentException exception) {
            return Result.failure(CredentialError.INVALID_INPUT);
        } catch (IllegalStateException exception) {
            return Result.failure(CredentialError.CREDENTIAL_NOT_USABLE);
        }
    }

    @Override
    @Transactional
    public Result<Credential, CredentialError> handle(ReplaceCredentialCommand command) {
        var found = credentialRepository.findById(command.credentialId());
        if (found.isEmpty()) return Result.failure(CredentialError.CREDENTIAL_NOT_FOUND);
        var credential = found.get();
        if (command.cardId() == null) return Result.failure(CredentialError.INVALID_INPUT);
        if (isCardInUse(credential.getPropertyId(), command.cardId())) return Result.failure(CredentialError.DUPLICATE_CARD_ID);
        Credential replacement;
        try {
            replacement = credential.replaceWith(command.cardId(), command.operatorId(), propertyClock.now());
        } catch (IllegalArgumentException exception) {
            return Result.failure(CredentialError.INVALID_INPUT);
        } catch (IllegalStateException exception) {
            return Result.failure(CredentialError.CREDENTIAL_NOT_USABLE);
        }
        credentialRepository.save(credential);
        return Result.success(credentialRepository.save(replacement));
    }

    @Override
    @Transactional
    public Result<List<Credential>, CredentialError> handle(EndGuestKeyCardsCommand command) {
        if (command.bookingId() == null || command.bookingId() <= 0 || command.endAt() == null)
            return Result.failure(CredentialError.INVALID_INPUT);
        var ended = credentialRepository.findAllByBookingId(command.bookingId()).stream()
                .filter(keyCard -> keyCard.endAt(command.endAt()))
                .map(credentialRepository::save)
                .toList();
        return Result.success(ended);
    }

    private boolean isCardInUse(Long propertyId, CardId cardId) {
        var now = propertyClock.now();
        return credentialRepository.findAllByPropertyIdAndCardId(propertyId, cardId).stream().anyMatch(credential -> credential.isUsableAt(now));
    }
}
