package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

/** Why a booking was cancelled; the other reason needs a note. */
public enum CancellationReason {
    GUEST_REQUEST("guest-request"),
    CHANGE_OF_PLANS("change-of-plans"),
    DUPLICATE_BOOKING("duplicate-booking"),
    PROPERTY_UNABLE("property-unable"),
    OTHER("other");

    private final String value;

    CancellationReason(String value) {
        this.value = value;
    }

    /** @return the name exchanged with the clients, in kebab case */
    public String value() {
        return value;
    }

    public static CancellationReason fromValue(String value) {
        if (value != null) {
            var normalized = value.trim().replace("_", "-");
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(normalized) || candidate.value.replace("-", "").equalsIgnoreCase(normalized))
                    return candidate;
        }
        throw new IllegalArgumentException("'%s' is not a valid cancellation reason".formatted(value));
    }
}
