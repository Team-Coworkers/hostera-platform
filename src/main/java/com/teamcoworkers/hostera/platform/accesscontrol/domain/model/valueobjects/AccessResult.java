package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

/** Whether the reader opened. */
public enum AccessResult {
    GRANTED("granted"),
    DENIED("denied");

    private final String value;

    AccessResult(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static AccessResult fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim()) || candidate.name().equalsIgnoreCase(value.trim()))
                    return candidate;
        throw new IllegalArgumentException("'%s' is not a valid access result".formatted(value));
    }
}
