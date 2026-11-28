package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

/** Identity document checked at the check-in. */
public enum DocumentType {
    DNI("dni"),
    PASSPORT("passport"),
    FOREIGN_RESIDENT_CARD("foreign-resident-card");

    private final String value;

    DocumentType(String value) {
        this.value = value;
    }

    /** @return the name exchanged with the clients, in kebab case */
    public String value() {
        return value;
    }

    public static DocumentType fromValue(String value) {
        if (value != null) {
            var normalized = value.trim().replace("_", "-");
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(normalized) || candidate.value.replace("-", "").equalsIgnoreCase(normalized))
                    return candidate;
        }
        throw new IllegalArgumentException("'%s' is not a valid document type".formatted(value));
    }
}
