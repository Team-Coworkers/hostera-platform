package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

import java.time.Instant;

/**
 * Why, when and by whom a credential was revoked. The {@code other} reason needs a note.
 *
 * @param operatorId staff member who revoked it; empty in the history of the first releases
 */
public record Revocation(RevocationReason reason, String note, Instant at, Long operatorId) {
    public Revocation {
        if (reason == null) reason = RevocationReason.OTHER;
        if (at == null) throw new IllegalArgumentException("The moment of the revocation is required");
        if (reason == RevocationReason.OTHER && (note == null || note.isBlank()) && operatorId != null)
            throw new IllegalArgumentException("A revocation for another reason needs a note");
        note = note == null ? "" : note.trim();
    }
}
