package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

/** How a payment was received. */
public enum PaymentMethod {
    CASH("cash"),
    CARD_TERMINAL("card-terminal"),
    BANK_TRANSFER("bank-transfer"),
    OTHER("other");

    private final String value;

    PaymentMethod(String value) {
        this.value = value;
    }

    /** @return the name exchanged with the clients, in kebab case */
    public String value() {
        return value;
    }

    public static PaymentMethod fromValue(String value) {
        if (value != null) {
            var normalized = value.trim().replace("_", "-");
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(normalized) || candidate.value.replace("-", "").equalsIgnoreCase(normalized))
                    return candidate;
        }
        throw new IllegalArgumentException("'%s' is not a valid payment method".formatted(value));
    }
}
