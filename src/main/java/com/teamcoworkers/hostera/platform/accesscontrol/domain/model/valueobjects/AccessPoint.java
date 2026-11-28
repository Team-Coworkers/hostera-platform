package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

/** Reader where a card was presented. */
public enum AccessPoint {
    MAIN_ENTRANCE("main-entrance"),
    ROOM_DOOR("room-door"),
    ELEVATOR("elevator"),
    SERVICE_CORRIDOR("service-corridor"),
    STORAGE_ROOM("storage-room");

    private final String value;

    AccessPoint(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static AccessPoint fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim()) || candidate.name().equalsIgnoreCase(value.trim()))
                    return candidate;
        throw new IllegalArgumentException("'%s' is not a valid access point".formatted(value));
    }
}
