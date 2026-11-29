package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

import java.time.Instant;

/**
 * When a credential opens doors: from its start until its end, which a staff credential may not have.
 */
public record ValidityPeriod(Instant validFrom, Instant validUntil) {
    public ValidityPeriod {
        if (validFrom == null) throw new IllegalArgumentException("The start of the validity is required");
        if (validUntil != null && !validUntil.isAfter(validFrom))
            throw new IllegalArgumentException("The end of the validity must be after its start");
    }

    /** @return the period ending at the moment, unless it already ended before */
    public ValidityPeriod endingAt(Instant moment) {
        if (validUntil != null && validUntil.isBefore(moment)) return this;
        return new ValidityPeriod(validFrom, moment.isAfter(validFrom) ? moment : validFrom.plusMillis(1));
    }
}
