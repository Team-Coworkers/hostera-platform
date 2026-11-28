package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

/** Why a credential was revoked. */
public enum RevocationReason {
    LOST_CARD("lost-card"),
    DAMAGED_CARD("damaged-card"),
    SECURITY_RISK("security-risk"),
    STAFF_LEFT("staff-left"),
    REPLACED("replaced"),
    OTHER("other");

    private final String value;

    RevocationReason(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static RevocationReason fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim()) || candidate.name().equalsIgnoreCase(value.trim()))
                    return candidate;
        throw new IllegalArgumentException("'%s' is not a valid revocation reason".formatted(value));
    }
}
