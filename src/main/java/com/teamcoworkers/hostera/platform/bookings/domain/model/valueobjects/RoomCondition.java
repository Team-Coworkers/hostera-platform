package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

/** How the room was left at the check-out. */
public enum RoomCondition {
    NO_ISSUES("no-issues"),
    NEEDS_ATTENTION("needs-attention");

    private final String value;

    RoomCondition(String value) {
        this.value = value;
    }

    /** @return the name exchanged with the clients, in kebab case */
    public String value() {
        return value;
    }

    public static RoomCondition fromValue(String value) {
        if (value != null) {
            var normalized = value.trim().replace("_", "-");
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(normalized) || candidate.value.replace("-", "").equalsIgnoreCase(normalized))
                    return candidate;
        }
        throw new IllegalArgumentException("'%s' is not a valid room condition".formatted(value));
    }
}
