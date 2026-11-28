package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

import java.util.Locale;
import java.util.regex.Pattern;

/** Identifier written on an RFID card: four hexadecimal characters, such as {@code 8F2A}. */
public record CardId(String value) {
    private static final Pattern FORMAT = Pattern.compile("^[0-9A-F]{4}$");

    public CardId {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("The card id is required");
        value = value.trim().toUpperCase(Locale.ROOT);
        if (!FORMAT.matcher(value).matches()) throw new IllegalArgumentException("The card id must be four hexadecimal characters");
    }

    @Override
    public String toString() {
        return value;
    }
}
