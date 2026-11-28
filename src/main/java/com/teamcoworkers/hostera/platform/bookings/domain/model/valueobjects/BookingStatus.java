package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

/** Status of a booking along the stay. */
public enum BookingStatus {
    PENDING("pending"),
    CONFIRMED("confirmed"),
    CHECKED_IN("checked-in"),
    CHECKED_OUT("checked-out"),
    CANCELLED("cancelled"),
    NO_SHOW("no-show");

    private final String value;

    BookingStatus(String value) {
        this.value = value;
    }

    /** @return the name exchanged with the clients, in kebab case */
    public String value() {
        return value;
    }

    /** @return whether a booking with this status holds its room for the nights of the stay */
    public boolean holdsRoom() {
        return this == PENDING || this == CONFIRMED || this == CHECKED_IN;
    }

    public static BookingStatus fromValue(String value) {
        if (value != null) {
            var normalized = value.trim().replace("_", "-");
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(normalized) || candidate.value.replace("-", "").equalsIgnoreCase(normalized))
                    return candidate;
        }
        throw new IllegalArgumentException("'%s' is not a valid booking status".formatted(value));
    }
}
