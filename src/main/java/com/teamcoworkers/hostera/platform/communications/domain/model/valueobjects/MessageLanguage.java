package com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects;

import java.util.Locale;

/** Language in which a message is written to the guest. */
public enum MessageLanguage {
    EN("en", Locale.ENGLISH),
    ES("es", Locale.forLanguageTag("es-PE"));

    private final String value;
    private final Locale locale;

    MessageLanguage(String value, Locale locale) {
        this.value = value;
        this.locale = locale;
    }

    /** @return the value exchanged with the clients */
    public String value() {
        return value;
    }

    public Locale locale() {
        return locale;
    }

    public static MessageLanguage fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim())) return candidate;
        throw new IllegalArgumentException("Message language must be one of: en, es");
    }
}
