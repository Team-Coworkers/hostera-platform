package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

/** How much of its total a booking has paid. */
public enum PaymentStatus {
    UNPAID("unpaid"),
    PARTIALLY_PAID("partially-paid"),
    PAID("paid");

    private final String value;

    PaymentStatus(String value) {
        this.value = value;
    }

    /** @return the name exchanged with the clients, in kebab case */
    public String value() {
        return value;
    }

    public static PaymentStatus fromValue(String value) {
        if (value != null) {
            var normalized = value.trim().replace("_", "-");
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(normalized) || candidate.value.replace("-", "").equalsIgnoreCase(normalized))
                    return candidate;
        }
        throw new IllegalArgumentException("'%s' is not a valid payment status".formatted(value));
    }
}
