package com.teamcoworkers.hostera.platform.accesscontrol.application.commands;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;

/** Revokes a credential as replaced and encodes a new card with the same access. */
public record ReplaceCredentialCommand(Long credentialId, CardId cardId, Long operatorId) {
}
