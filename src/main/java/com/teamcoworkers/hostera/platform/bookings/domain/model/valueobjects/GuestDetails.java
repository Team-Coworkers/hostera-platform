package com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects;

import java.util.regex.Pattern;

/** Who the booking is for and how to reach them. */
public record GuestDetails(String name, String email, String phone, PreferredLanguage preferredLanguage) {
    public static final int MAX_NAME_LENGTH = 120;
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public GuestDetails {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("The guest name is required");
        if (email == null || !EMAIL.matcher(email.trim()).matches())
            throw new IllegalArgumentException("The guest email is not a valid email address");
        if (preferredLanguage == null) throw new IllegalArgumentException("The preferred language is required");
        name = name.trim();
        if (name.length() > MAX_NAME_LENGTH) throw new IllegalArgumentException("The guest name is too long");
        email = email.trim();
        phone = phone == null || phone.isBlank() ? null : phone.trim();
    }
}
