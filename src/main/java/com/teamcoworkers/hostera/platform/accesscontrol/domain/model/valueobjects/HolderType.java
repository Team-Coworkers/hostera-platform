package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

/** Who holds a credential. */
public enum HolderType {
    GUEST("guest"),
    STAFF("staff");

    private final String value;

    HolderType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static HolderType fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim()) || candidate.name().equalsIgnoreCase(value.trim()))
                    return candidate;
        throw new IllegalArgumentException("'%s' is not a valid holder type".formatted(value));
    }
}
