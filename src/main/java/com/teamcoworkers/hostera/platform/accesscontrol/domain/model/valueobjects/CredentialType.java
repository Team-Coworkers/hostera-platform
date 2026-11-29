package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

/** Kind of credential. */
public enum CredentialType {
    GUEST_KEY_CARD("guest-key-card"),
    STAFF_CREDENTIAL("staff-credential");

    private final String value;

    CredentialType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static CredentialType fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim()) || candidate.name().equalsIgnoreCase(value.trim()))
                    return candidate;
        throw new IllegalArgumentException("'%s' is not a valid credential type".formatted(value));
    }
}
