package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

/** Why a reader did not open. */
public enum DenialReason {
    OUTSIDE_SCOPE("outside-scope"),
    NOT_ACTIVE_YET("not-active-yet"),
    EXPIRED("expired"),
    REVOKED("revoked");

    private final String value;

    DenialReason(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static DenialReason fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim()) || candidate.name().equalsIgnoreCase(value.trim()))
                    return candidate;
        throw new IllegalArgumentException("'%s' is not a valid denial reason".formatted(value));
    }
}
