package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

/** Language in which the guest is written to. */
public enum PreferredLanguage {
    ES("es"),
    EN("en");

    private final String value;

    PreferredLanguage(String value) {
        this.value = value;
    }

    /** @return the name exchanged with the clients, in kebab case */
    public String value() {
        return value;
    }

    public static PreferredLanguage fromValue(String value) {
        if (value != null) {
            var normalized = value.trim().replace("_", "-");
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(normalized) || candidate.value.replace("-", "").equalsIgnoreCase(normalized))
                    return candidate;
        }
        throw new IllegalArgumentException("'%s' is not a valid preferred language".formatted(value));
    }
}
