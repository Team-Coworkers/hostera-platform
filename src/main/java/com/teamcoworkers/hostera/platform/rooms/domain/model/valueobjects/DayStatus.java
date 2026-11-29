package com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects;

/**
 * Status of a room on one day, as the availability calendar shows it. A day held by a booking is
 * {@code booked} or {@code occupied}; otherwise it takes the operational status of the room for
 * that day, or {@code available}.
 */
public enum DayStatus {
    AVAILABLE("available"),
    BOOKED("booked"),
    OCCUPIED("occupied"),
    NEEDS_CLEANING("needs-cleaning"),
    BLOCKED("blocked"),
    OUT_OF_SERVICE("out-of-service");

    private final String value;

    DayStatus(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static DayStatus fromOperationalStatus(OperationalStatus status) {
        if (status == null) return AVAILABLE;
        return switch (status) {
            case BLOCKED -> BLOCKED;
            case OUT_OF_SERVICE -> OUT_OF_SERVICE;
            case NEEDS_CLEANING -> NEEDS_CLEANING;
        };
    }

    public static DayStatus fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim())) return candidate;
        throw new IllegalArgumentException("Day status must be one of: available, booked, occupied, needs-cleaning, blocked, out-of-service");
    }
}
