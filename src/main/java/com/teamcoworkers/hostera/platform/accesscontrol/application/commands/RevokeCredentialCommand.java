package com.teamcoworkers.hostera.platform.accesscontrol.application.commands;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.RevocationReason;

/** Revokes an active or scheduled credential; the other reason needs a note. */
public record RevokeCredentialCommand(Long credentialId, RevocationReason reason, String note, Long operatorId) {
}
