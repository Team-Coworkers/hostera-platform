package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

/** Areas that a staff credential opens, besides the main entrance and the elevator. */
public enum StaffScope {
    SERVICE_AREAS("service-areas"),
    ALL_ROOMS("all-rooms"),
    ALL_AREAS("all-areas");

    private final String value;

    StaffScope(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static StaffScope fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim()) || candidate.name().equalsIgnoreCase(value.trim()))
                    return candidate;
        throw new IllegalArgumentException("'%s' is not a valid access scope".formatted(value));
    }
}
